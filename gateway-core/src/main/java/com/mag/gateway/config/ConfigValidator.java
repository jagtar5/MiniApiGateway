package com.mag.gateway.config;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Validates a candidate snapshot BEFORE it may replace the live one. Pure function of its
 * input: no I/O, no shared state, therefore trivially thread-safe.
 */
public class ConfigValidator {

    private final Supplier<Set<String>> knownAlgorithms;

    /** @param knownAlgorithms supplier so algorithms registered later (OCP) are still accepted */
    public ConfigValidator(Supplier<Set<String>> knownAlgorithms) {
        this.knownAlgorithms = java.util.Objects.requireNonNull(knownAlgorithms, "knownAlgorithms");
    }

    public List<FieldError> validate(ConfigSnapshot snapshot) {
        List<FieldError> errors = new ArrayList<>();
        Set<String> routeIds = new HashSet<>();

        validateRoutes(snapshot.routes(), routeIds, errors);
        validateRules(snapshot.rules(), routeIds, errors);
        return List.copyOf(errors);
    }

    public void validateOrThrow(ConfigSnapshot snapshot) {
        List<FieldError> errors = validate(snapshot);
        if (!errors.isEmpty()) {
            throw new ConfigValidationException(errors);
        }
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    private static void validateRoutes(List<RouteConfig> routes, Set<String> routeIds, List<FieldError> errors) {
        for (int i = 0; i < routes.size(); i++) {
            validateRoute(routes.get(i), "routes[" + i + "].", routeIds, errors);
        }
    }

    private static void validateRoute(
            RouteConfig route, String prefix, Set<String> routeIds, List<FieldError> errors) {
        if (isBlank(route.id())) {
            errors.add(new FieldError(prefix + "id", "must not be blank"));
        } else if (!routeIds.add(route.id())) {
            errors.add(new FieldError(prefix + "id", "duplicate route id '" + route.id() + "'"));
        }
        if (isBlank(route.pathPattern())) {
            errors.add(new FieldError(prefix + "pathPattern", "must not be blank"));
        } else if (!route.pathPattern().startsWith("/")) {
            errors.add(new FieldError(prefix + "pathPattern", "must start with '/'"));
        }
        if (isBlank(route.upstreamUrl())) {
            errors.add(new FieldError(prefix + "upstreamUrl", "must not be blank"));
        } else if (!isHttpUrl(route.upstreamUrl())) {
            errors.add(new FieldError(prefix + "upstreamUrl", "must be an absolute http(s) URL"));
        }
        if (route.cacheTtlSeconds() < 0) {
            errors.add(new FieldError(prefix + "cacheTtlSeconds", "must be >= 0 (0 disables caching)"));
        }
        if (route.timeoutMs() <= 0) {
            errors.add(new FieldError(prefix + "timeoutMs", "must be > 0"));
        }
    }

    private void validateRules(List<RateLimitRuleConfig> rules, Set<String> routeIds, List<FieldError> errors) {
        Set<String> known = lower(knownAlgorithms.get());
        Set<String> ruledRoutes = new HashSet<>();
        for (int i = 0; i < rules.size(); i++) {
            validateRule(rules.get(i), "rules[" + i + "].", routeIds, ruledRoutes, known, errors);
        }
    }

    private static void validateRule(
            RateLimitRuleConfig rule,
            String prefix,
            Set<String> routeIds,
            Set<String> ruledRoutes,
            Set<String> known,
            List<FieldError> errors) {
        if (isBlank(rule.routeId())) {
            errors.add(new FieldError(prefix + "routeId", "must not be blank"));
        } else {
            if (!routeIds.contains(rule.routeId())) {
                errors.add(new FieldError(
                        prefix + "routeId", "references unknown route '" + rule.routeId() + "'"));
            }
            if (!ruledRoutes.add(rule.routeId())) {
                errors.add(new FieldError(
                        prefix + "routeId", "route '" + rule.routeId() + "' already has a rule"));
            }
        }
        if (isBlank(rule.algorithm())) {
            errors.add(new FieldError(prefix + "algorithm", "must not be blank"));
        } else if (!known.contains(rule.algorithm().trim().toLowerCase(Locale.ROOT))) {
            errors.add(new FieldError(prefix + "algorithm",
                    "unknown algorithm '" + rule.algorithm() + "', expected one of " + known));
        }
        if (rule.limit() <= 0) {
            errors.add(new FieldError(prefix + "limit", "must be > 0"));
        }
        if (rule.windowSeconds() <= 0) {
            errors.add(new FieldError(prefix + "windowSeconds", "must be > 0"));
        }
    }

    private static boolean isHttpUrl(String s) {
        try {
            URI u = new URI(s.trim());
            String scheme = u.getScheme();
            return u.getHost() != null && scheme != null
                    && (scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"));
        } catch (URISyntaxException e) {
            return false;
        }
    }

    private static Set<String> lower(Set<String> in) {
        Set<String> out = new java.util.TreeSet<>();
        for (String s : in) {
            out.add(s.toLowerCase(Locale.ROOT));
        }
        return out;
    }
}
