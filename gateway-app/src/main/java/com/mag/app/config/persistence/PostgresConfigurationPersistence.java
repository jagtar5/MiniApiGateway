package com.mag.app.config.persistence;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mag.core.config.ConfigSnapshot;
import com.mag.core.config.RouteConfig;
import com.mag.gateway.config.RateLimitRuleConfig;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@Profile("!mock")
public class PostgresConfigurationPersistence implements ConfigurationPersistence {

    private static final TypeReference<List<String>> STRING_LIST_TYPE = new TypeReference<>() { };
    private static final String SELECT_ROUTES = "SELECT id, path_pattern, upstream_url, upstream_urls, methods, "
            + "auth_required, cache_enabled, cache_ttl_seconds, priority FROM routes ORDER BY priority DESC, id";
    private static final String INSERT_ROUTE = "INSERT INTO routes (id, path_pattern, upstream_url, upstream_urls, "
            + "methods, auth_required, cache_enabled, cache_ttl_seconds, priority) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    public PostgresConfigurationPersistence(JdbcTemplate jdbcTemplate, ObjectMapper objectMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<PersistedConfiguration> load() {
        List<RouteConfig> routes = jdbcTemplate.query(SELECT_ROUTES, this::mapRoute);
        Map<String, RateLimitRuleConfig> rules = jdbcTemplate.query(
                        "SELECT route_id, algorithm, max_requests, window_seconds FROM rate_limit_rules",
                        (resultSet, rowNumber) -> new RateLimitRuleConfig(
                                resultSet.getString("route_id"),
                                resultSet.getString("algorithm"),
                                resultSet.getInt("max_requests"),
                                resultSet.getInt("window_seconds")))
                .stream()
                .collect(Collectors.toUnmodifiableMap(RateLimitRuleConfig::routeId, Function.identity()));
        Long version = jdbcTemplate.queryForObject("SELECT MAX(version) FROM config_versions", Long.class);

        if (version == null && routes.isEmpty() && rules.isEmpty()) {
            return Optional.empty();
        }
        ConfigSnapshot snapshot = new ConfigSnapshot(version == null ? 0L : version, routes);
        return Optional.of(new PersistedConfiguration(snapshot, rules));
    }

    @Override
    @Transactional
    public void save(PersistedConfiguration configuration) {
        jdbcTemplate.update("DELETE FROM rate_limit_rules");
        jdbcTemplate.update("DELETE FROM routes");

        for (RouteConfig route : configuration.snapshot().routes()) {
            if (route.getUpstreamUrls().isEmpty()) {
                throw new IllegalArgumentException("Route " + route.getId() + " must have an upstream URL");
            }
            jdbcTemplate.update(
                    INSERT_ROUTE,
                    route.getId(),
                    route.getPathPattern(),
                    route.getUpstreamUrls().get(0),
                    serializeStrings(route.getUpstreamUrls()),
                    serializeStrings(route.getMethods()),
                    route.isAuthRequired(),
                    route.isCacheEnabled(),
                    route.getCacheTtlSeconds(),
                    route.getPriority());
        }

        for (RateLimitRuleConfig rule : configuration.rateLimitRules().values()) {
            jdbcTemplate.update(
                    "INSERT INTO rate_limit_rules (route_id, algorithm, max_requests, window_seconds) "
                            + "VALUES (?, ?, ?, ?)",
                    rule.routeId(),
                    rule.algorithm(),
                    rule.limit(),
                    rule.windowSeconds());
        }

        jdbcTemplate.update(
                "INSERT INTO config_versions (version, route_count, rule_count) VALUES (?, ?, ?)",
                configuration.snapshot().getVersion(),
                configuration.snapshot().getRoutes().size(),
                configuration.rateLimitRules().size());
    }

    private RouteConfig mapRoute(ResultSet resultSet, int rowNumber) throws SQLException {
        return RouteConfig.builder()
                .id(resultSet.getString("id"))
                .pathPattern(resultSet.getString("path_pattern"))
                .upstreamUrls(parseStrings(resultSet.getString("upstream_urls")))
                .methods(parseStrings(resultSet.getString("methods")))
                .authRequired(resultSet.getBoolean("auth_required"))
                .cacheEnabled(resultSet.getBoolean("cache_enabled"))
                .cacheTtlSeconds(resultSet.getLong("cache_ttl_seconds"))
                .priority(resultSet.getInt("priority"))
                .build();
    }

    private String serializeStrings(List<String> values) {
        try {
            return objectMapper.writeValueAsString(values);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Unable to serialize route configuration", exception);
        }
    }

    private List<String> parseStrings(String value) {
        try {
            return objectMapper.readValue(value, STRING_LIST_TYPE);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Unable to read route configuration from the database", exception);
        }
    }
}
