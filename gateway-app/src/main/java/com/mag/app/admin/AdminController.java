package com.mag.app.admin;

import com.mag.app.config.AtomicConfigStore;
import com.mag.app.config.persistence.ConfigurationPersistence;
import com.mag.app.config.persistence.PersistedConfiguration;
import com.mag.app.metrics.GatewayMetrics;
import com.mag.core.config.ConfigSnapshot;
import com.mag.core.config.RouteConfig;
import com.mag.core.exception.InvalidConfigurationException;
import com.mag.core.resilience.CircuitBreaker;
import com.mag.gateway.config.RateLimitRuleConfig;
import com.mag.gateway.ratelimit.RateLimitConfig;
import com.mag.gateway.ratelimit.RateLimiterFactory;
import com.mag.gateway.ratelimit.RateLimiterRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.ArrayList;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * M-E: Configuration &amp; Admin — Admin REST API (Spring shell).
 *
 * Provides runtime management endpoints for routes, rules, and metrics.
 * Security: protected by admin credential header (MAG-QR-07).
 */
@RestController
@RequestMapping("/admin")
public class AdminController {

    private final AtomicConfigStore configStore;
    private final CircuitBreaker circuitBreaker;
    private final GatewayMetrics metrics;
    private final RateLimiterFactory rateLimiterFactory;
    private final RateLimiterRegistry rateLimiterRegistry;
    private final ConfigurationPersistence persistence;
    private volatile Map<String, RateLimitRuleConfig> rateLimitRules = Map.of();

    @Value("${mag.admin.credential:change-me-before-production}")
    private String adminCredential;

    public AdminController(
            AtomicConfigStore configStore,
            CircuitBreaker circuitBreaker,
            GatewayMetrics metrics,
            RateLimiterFactory rateLimiterFactory,
            RateLimiterRegistry rateLimiterRegistry,
            ConfigurationPersistence persistence) {
        this.configStore = configStore;
        this.circuitBreaker = circuitBreaker;
        this.metrics = metrics;
        this.rateLimiterFactory = rateLimiterFactory;
        this.rateLimiterRegistry = rateLimiterRegistry;
        this.persistence = persistence;
        this.rateLimitRules = persistence.load()
                .map(PersistedConfiguration::rateLimitRules)
                .orElseGet(Map::of);
        rateLimiterRegistry.replaceAll(toRateLimitConfigs(this.rateLimitRules));
    }

    private boolean isAuthorized(String authHeader) {
        if (authHeader == null || authHeader.isBlank()) {
            return false;
        }
        String token = authHeader.startsWith("Bearer ") ? authHeader.substring(7).trim() : authHeader.trim();
        return adminCredential.equals(token);
    }

    // ---- Metrics ---------------------------------------------------------

    @GetMapping("/metrics")
    public ResponseEntity<?> metrics(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        if (!isAuthorized(authHeader)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Unauthorized: valid admin credential required (MAG-QR-07)"));
        }

        return ResponseEntity.ok(Map.of(
                "allowedRequests", metrics.getAllowedRequests(),
                "blockedRequests", metrics.getBlockedRequests(),
                "cacheHits", metrics.getCacheHits(),
                "cacheMisses", metrics.getCacheMisses(),
                "cacheHitRatio", metrics.getCacheHitRatio(),
                "circuitState", circuitBreaker.getStateName()
        ));
    }

    // ---- Routes ----------------------------------------------------------

    @GetMapping("/routes")
    public ResponseEntity<?> listRoutes(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        if (!isAuthorized(authHeader)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Unauthorized: valid admin credential required (MAG-QR-07)"));
        }

        ConfigSnapshot snapshot = configStore.getSnapshot();
        return ResponseEntity.ok(snapshot.getRoutes());
    }

    @GetMapping("/rules")
    public ResponseEntity<?> listRateLimitRules(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        if (!isAuthorized(authHeader)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Unauthorized: valid admin credential required (MAG-QR-07)"));
        }
        return ResponseEntity.ok(List.copyOf(rateLimitRules.values()));
    }

    @PutMapping("/rules/{routeId}")
    public synchronized ResponseEntity<?> updateRateLimitRule(
            @PathVariable("routeId") String routeId,
            @RequestBody RateLimitRuleConfig rule,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        if (!isAuthorized(authHeader)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Unauthorized: valid admin credential required (MAG-QR-07)"));
        }
        if (rule == null || !routeId.equals(rule.routeId())) {
            return ResponseEntity.badRequest().body(Map.of("error", "routeId must match the request path"));
        }
        boolean routeExists = configStore.getSnapshot().getRoutes().stream()
                .anyMatch(route -> route.getId().equals(routeId));
        if (!routeExists) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Route with ID " + routeId + " not found"));
        }
        if (rule.limit() <= 0 || rule.windowSeconds() <= 0
                || !rateLimiterFactory.isRegistered(rule.algorithm())) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "algorithm must be registered and limit/windowSeconds must be positive"));
        }

        Map<String, RateLimitRuleConfig> updated = new HashMap<>(rateLimitRules);
        updated.put(routeId, rule);
        persistence.save(new PersistedConfiguration(configStore.getSnapshot(), updated));
        rateLimiterRegistry.replaceAll(toRateLimitConfigs(updated));
        rateLimitRules = Map.copyOf(updated);
        return ResponseEntity.ok(rule);
    }

    @DeleteMapping("/rules/{routeId}")
    public synchronized ResponseEntity<?> deleteRateLimitRule(
            @PathVariable("routeId") String routeId,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        if (!isAuthorized(authHeader)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Unauthorized: valid admin credential required (MAG-QR-07)"));
        }
        if (!rateLimitRules.containsKey(routeId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Rate-limit rule for route " + routeId + " not found"));
        }

        Map<String, RateLimitRuleConfig> updated = new HashMap<>(rateLimitRules);
        updated.remove(routeId);
        persistence.save(new PersistedConfiguration(configStore.getSnapshot(), updated));
        rateLimiterRegistry.replaceAll(toRateLimitConfigs(updated));
        rateLimitRules = Map.copyOf(updated);
        return ResponseEntity.ok(Map.of("deleted", routeId));
    }

    @PutMapping("/routes/{id}")
    public synchronized ResponseEntity<?> updateRoute(
            @PathVariable("id") String id,
            @RequestBody Map<String, Object> payload,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        if (!isAuthorized(authHeader)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Unauthorized: valid admin credential required (MAG-QR-07)"));
        }
        String payloadError = routeUpdatePayloadError(payload);
        if (payloadError != null) {
            return ResponseEntity.badRequest().body(Map.of("error", payloadError));
        }

        ConfigSnapshot currentSnapshot = configStore.getSnapshot();
        List<RouteConfig> updatedRoutes = new ArrayList<>();
        RouteConfig updated = null;

        for (RouteConfig route : currentSnapshot.getRoutes()) {
            if (route.getId().equals(id)) {
                try {
                    updated = applyRouteUpdate(route, payload);
                } catch (InvalidConfigurationException exception) {
                    return ResponseEntity.badRequest().body(Map.of("error", exception.getMessage()));
                }
                updatedRoutes.add(updated);
            } else {
                updatedRoutes.add(route);
            }
        }

        if (updated == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Route with ID " + id + " not found"));
        }

        ConfigSnapshot snapshot = new ConfigSnapshot(currentSnapshot.getVersion() + 1, updatedRoutes);
        persistence.save(new PersistedConfiguration(snapshot, rateLimitRules));
        configStore.publish(snapshot);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/routes")
    public synchronized ResponseEntity<?> createRoute(
            @RequestBody Map<String, Object> payload,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        if (!isAuthorized(authHeader)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Unauthorized: valid admin credential required (MAG-QR-07)"));
        }

        RouteParseResult parsed = parseRouteInput(payload);
        if (parsed.input() == null) {
            return ResponseEntity.badRequest().body(Map.of("error", parsed.error()));
        }
        RouteInput input = parsed.input();

        ConfigSnapshot current = configStore.getSnapshot();
        if (current.getRoutes().stream().anyMatch(route -> route.getId().equals(input.id()))) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "Route ID already exists"));
        }

        RouteConfig newRoute;
        try {
            newRoute = toRouteConfig(input);
        } catch (InvalidConfigurationException exception) {
            return ResponseEntity.badRequest().body(Map.of("error", exception.getMessage()));
        }

        List<RouteConfig> list = new ArrayList<>(current.getRoutes());
        list.add(newRoute);
        ConfigSnapshot snapshot = new ConfigSnapshot(current.getVersion() + 1, list);
        persistence.save(new PersistedConfiguration(snapshot, rateLimitRules));
        configStore.publish(snapshot);

        return ResponseEntity.status(HttpStatus.CREATED).body(newRoute);
    }

    @DeleteMapping("/routes/{id}")
    public synchronized ResponseEntity<?> deleteRoute(
            @PathVariable("id") String id,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {
        if (!isAuthorized(authHeader)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Unauthorized: valid admin credential required (MAG-QR-07)"));
        }

        ConfigSnapshot current = configStore.getSnapshot();
        List<RouteConfig> remaining = current.getRoutes().stream()
                .filter(r -> !r.getId().equals(id))
                .toList();
        if (remaining.size() == current.getRoutes().size()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Route with ID " + id + " not found"));
        }

        ConfigSnapshot snapshot = new ConfigSnapshot(current.getVersion() + 1, remaining);
        Map<String, RateLimitRuleConfig> updated = new HashMap<>(rateLimitRules);
        updated.remove(id);
        persistence.save(new PersistedConfiguration(snapshot, updated));
        if (rateLimitRules.containsKey(id)) {
            rateLimiterRegistry.replaceAll(toRateLimitConfigs(updated));
            rateLimitRules = Map.copyOf(updated);
        }
        configStore.publish(snapshot);
        return ResponseEntity.ok(Map.of("deleted", id));
    }

    private static List<String> stringList(Object value) {
        if (!(value instanceof List<?> values)
                || values.stream().anyMatch(item -> !(item instanceof String))) {
            return null;
        }
        return values.stream().map(String.class::cast).toList();
    }

    private static String routeUpdatePayloadError(Map<String, Object> payload) {
        if (payload == null) {
            return "request body must be an object";
        }
        if (payload.containsKey("cacheTtlSeconds")
                && !(payload.get("cacheTtlSeconds") instanceof Number)) {
            return "cacheTtlSeconds must be a number";
        }
        if (payload.containsKey("cacheEnabled")
                && !(payload.get("cacheEnabled") instanceof Boolean)) {
            return "cacheEnabled must be a boolean";
        }
        return null;
    }

    private static RouteConfig applyRouteUpdate(RouteConfig route, Map<String, Object> payload) {
        long newTtl = payload.containsKey("cacheTtlSeconds")
                ? ((Number) payload.get("cacheTtlSeconds")).longValue()
                : route.getCacheTtlSeconds();
        boolean cacheEnabled = payload.containsKey("cacheEnabled")
                ? (Boolean) payload.get("cacheEnabled")
                : route.isCacheEnabled();
        return RouteConfig.builder()
                .id(route.getId())
                .pathPattern(route.getPathPattern())
                .upstreamUrls(route.getUpstreamUrls())
                .methods(route.getMethods())
                .authRequired(route.isAuthRequired())
                .cacheEnabled(cacheEnabled)
                .cacheTtlSeconds(newTtl)
                .priority(route.getPriority())
                .build();
    }

    private static RouteParseResult parseRouteInput(Map<String, Object> payload) {
        if (payload == null) {
            return new RouteParseResult(null, "request body must be an object");
        }
        if (!(payload.get("id") instanceof String id)) {
            return new RouteParseResult(null, "id must be a string");
        }
        if (!(payload.get("pathPattern") instanceof String pathPattern)) {
            return new RouteParseResult(null, "pathPattern must be a string");
        }

        List<String> upstreamUrls = payload.containsKey("upstreamUrls")
                ? stringList(payload.get("upstreamUrls"))
                : List.of();
        List<String> methods = payload.containsKey("methods")
                ? stringList(payload.get("methods"))
                : List.of("GET");
        Object authRequiredValue = payload.getOrDefault("authRequired", Boolean.FALSE);
        Object cacheEnabledValue = payload.getOrDefault("cacheEnabled", Boolean.FALSE);
        Object cacheTtlValue = payload.getOrDefault("cacheTtlSeconds", 30);
        Object priorityValue = payload.getOrDefault("priority", 10);
        String inputError = createRouteInputError(
                upstreamUrls, methods, authRequiredValue, cacheEnabledValue, cacheTtlValue, priorityValue);
        if (inputError != null) {
            return new RouteParseResult(null, inputError);
        }

        RouteInput input = new RouteInput(
                id, pathPattern, upstreamUrls, methods, (Boolean) authRequiredValue, (Boolean) cacheEnabledValue,
                ((Number) cacheTtlValue).longValue(), ((Number) priorityValue).intValue());
        return new RouteParseResult(input, null);
    }

    private static String createRouteInputError(
            List<String> upstreamUrls,
            List<String> methods,
            Object authRequired,
            Object cacheEnabled,
            Object cacheTtl,
            Object priority) {
        if (!isValidUpstreamUrls(upstreamUrls)) {
            return "upstreamUrls must include at least one valid absolute HTTP(S) URL";
        }
        if (methods == null || methods.isEmpty() || methods.stream().anyMatch(String::isBlank)) {
            return "methods must be a non-empty list of method names";
        }
        if (!(authRequired instanceof Boolean)) {
            return "authRequired must be a boolean";
        }
        if (!(cacheEnabled instanceof Boolean)) {
            return "cacheEnabled must be a boolean";
        }
        if (!(cacheTtl instanceof Number)) {
            return "cacheTtlSeconds must be a number";
        }
        if (!(priority instanceof Number)) {
            return "priority must be a number";
        }
        return null;
    }

    private static RouteConfig toRouteConfig(RouteInput input) {
        return RouteConfig.builder()
                .id(input.id())
                .pathPattern(input.pathPattern())
                .upstreamUrls(input.upstreamUrls())
                .methods(input.methods())
                .authRequired(input.authRequired())
                .cacheEnabled(input.cacheEnabled())
                .cacheTtlSeconds(input.cacheTtlSeconds())
                .priority(input.priority())
                .build();
    }

    private static boolean isValidUpstreamUrls(List<String> upstreamUrls) {
        if (upstreamUrls == null || upstreamUrls.isEmpty()) {
            return false;
        }
        for (String value : upstreamUrls) {
            try {
                URI uri = URI.create(value);
                if (!uri.isAbsolute()
                        || uri.getHost() == null
                        || !("http".equalsIgnoreCase(uri.getScheme())
                        || "https".equalsIgnoreCase(uri.getScheme()))) {
                    return false;
                }
            } catch (IllegalArgumentException exception) {
                return false;
            }
        }
        return true;
    }

    private record RouteInput(
            String id,
            String pathPattern,
            List<String> upstreamUrls,
            List<String> methods,
            boolean authRequired,
            boolean cacheEnabled,
            long cacheTtlSeconds,
            int priority) { }

    private record RouteParseResult(RouteInput input, String error) { }

    private static Map<String, RateLimitConfig> toRateLimitConfigs(Map<String, RateLimitRuleConfig> rules) {
        Map<String, RateLimitConfig> configs = new HashMap<>();
        rules.forEach((routeId, rule) -> configs.put(routeId,
                new RateLimitConfig(rule.algorithm(), rule.limit(), Duration.ofSeconds(rule.windowSeconds()))));
        return configs;
    }
}
