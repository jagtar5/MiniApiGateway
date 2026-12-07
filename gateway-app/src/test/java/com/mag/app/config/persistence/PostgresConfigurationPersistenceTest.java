package com.mag.app.config.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mag.core.config.ConfigSnapshot;
import com.mag.core.config.RouteConfig;
import com.mag.gateway.config.RateLimitRuleConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.ArgumentCaptor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.startsWith;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PostgresConfigurationPersistenceTest {

    private JdbcTemplate jdbcTemplate;
    private PostgresConfigurationPersistence persistence;

    @BeforeEach
    void setUp() {
        jdbcTemplate = mock(JdbcTemplate.class);
        persistence = new PostgresConfigurationPersistence(jdbcTemplate, new ObjectMapper());
    }

    @Test
    void loadMapsRouteAndRuleRowsIntoAConfigurationSnapshot() throws SQLException {
        ResultSet routeRow = mock(ResultSet.class);
        when(routeRow.getString("id")).thenReturn("route-1");
        when(routeRow.getString("path_pattern")).thenReturn("/api/one");
        when(routeRow.getString("upstream_urls")).thenReturn("[\"http://localhost:9090/one\",\"http://backup/one\"]");
        when(routeRow.getString("methods")).thenReturn("[\"GET\",\"POST\"]");
        when(routeRow.getBoolean("auth_required")).thenReturn(true);
        when(routeRow.getBoolean("cache_enabled")).thenReturn(true);
        when(routeRow.getLong("cache_ttl_seconds")).thenReturn(45L);
        when(routeRow.getInt("priority")).thenReturn(7);

        ResultSet ruleRow = mock(ResultSet.class);
        when(ruleRow.getString("route_id")).thenReturn("route-1");
        when(ruleRow.getString("algorithm")).thenReturn("fixed-window");
        when(ruleRow.getInt("max_requests")).thenReturn(10);
        when(ruleRow.getInt("window_seconds")).thenReturn(60);

        when(jdbcTemplate.query(
                contains("upstream_urls"),
                ArgumentMatchers.<RowMapper<RouteConfig>>any()))
                .thenAnswer(invocation -> {
                    RowMapper<RouteConfig> mapper = invocation.getArgument(1);
                    return List.of(mapper.mapRow(routeRow, 0));
                });
        when(jdbcTemplate.query(startsWith("SELECT route_id"),
                ArgumentMatchers.<RowMapper<RateLimitRuleConfig>>any()))
                .thenAnswer(invocation -> {
                    RowMapper<RateLimitRuleConfig> mapper = invocation.getArgument(1);
                    return List.of(mapper.mapRow(ruleRow, 0));
                });
        when(jdbcTemplate.queryForObject("SELECT MAX(version) FROM config_versions", Long.class))
                .thenReturn(9L);

        Optional<PersistedConfiguration> result = persistence.load();

        assertTrue(result.isPresent());
        PersistedConfiguration loaded = result.orElseThrow();
        assertEquals(9L, loaded.snapshot().getVersion());
        assertEquals(List.of("http://localhost:9090/one", "http://backup/one"),
                loaded.snapshot().getRoutes().get(0).getUpstreamUrls());
        assertEquals(List.of("GET", "POST"), loaded.snapshot().getRoutes().get(0).getMethods());
        assertEquals(45L, loaded.snapshot().getRoutes().get(0).getCacheTtlSeconds());
        assertEquals(new RateLimitRuleConfig("route-1", "fixed-window", 10, 60),
                loaded.rateLimitRules().get("route-1"));
    }

    @Test
    void loadReturnsEmptyWhenNoPersistedConfigurationExists() {
        when(jdbcTemplate.query(startsWith("SELECT id"), ArgumentMatchers.<RowMapper<RouteConfig>>any()))
                .thenReturn(List.of());
        when(jdbcTemplate.query(startsWith("SELECT route_id"),
                ArgumentMatchers.<RowMapper<RateLimitRuleConfig>>any()))
                .thenReturn(List.of());
        when(jdbcTemplate.queryForObject("SELECT MAX(version) FROM config_versions", Long.class))
                .thenReturn(null);

        assertFalse(persistence.load().isPresent());
    }

    @Test
    void saveWritesRoutesRulesAndVersionInOnePersistenceOperation() {
        doReturn(1).when(jdbcTemplate).update(anyString());
        doReturn(1).when(jdbcTemplate).update(anyString(), any(Object[].class));
        RouteConfig route = RouteConfig.builder()
                .id("route-1")
                .pathPattern("/api/one")
                .upstreamUrls(List.of("http://localhost:9090/one", "http://backup/one"))
                .methods(List.of("GET", "POST"))
                .authRequired(true)
                .cacheEnabled(true)
                .cacheTtlSeconds(45)
                .priority(7)
                .build();
        RateLimitRuleConfig rule = new RateLimitRuleConfig("route-1", "fixed-window", 10, 60);
        PersistedConfiguration configuration = new PersistedConfiguration(
                new ConfigSnapshot(10, List.of(route)),
                Map.of(rule.routeId(), rule));

        persistence.save(configuration);

        ArgumentCaptor<String> sql = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Object[]> arguments = ArgumentCaptor.forClass(Object[].class);
        verify(jdbcTemplate, times(3)).update(sql.capture(), arguments.capture());
        int routeInsert = sql.getAllValues().indexOf(
                "INSERT INTO routes (id, path_pattern, upstream_url, upstream_urls, methods, "
                        + "auth_required, cache_enabled, cache_ttl_seconds, priority) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)");
        assertTrue(routeInsert >= 0);
        assertEquals("[\"http://localhost:9090/one\",\"http://backup/one\"]",
                arguments.getAllValues().get(routeInsert)[3]);
        assertTrue(sql.getAllValues().stream().anyMatch(value -> value.startsWith(
                "INSERT INTO rate_limit_rules")));
        assertTrue(sql.getAllValues().stream().anyMatch(value -> value.startsWith(
                "INSERT INTO config_versions")));
    }

    @Test
    void saveRejectsRoutesWithoutAnUpstreamUrl() {
        RouteConfig route = RouteConfig.builder()
                .id("route-1")
                .pathPattern("/api/one")
                .build();
        PersistedConfiguration configuration = new PersistedConfiguration(
                new ConfigSnapshot(1, List.of(route)),
                Map.of());

        assertThrows(IllegalArgumentException.class, () -> persistence.save(configuration));
    }

}
