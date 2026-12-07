package com.mag.app.config.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mag.core.config.ConfigSnapshot;
import com.mag.core.config.RouteConfig;
import com.mag.gateway.config.RateLimitRuleConfig;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Testcontainers(disabledWithoutDocker = true)
class PostgresConfigurationPersistenceIntegrationTest {

    @Container
    private static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>("postgres:16-alpine");

    @Test
    void flywaySchemaRoundTripsActiveRoutesAndRules() {
        DriverManagerDataSource dataSource = new DriverManagerDataSource(
                POSTGRES.getJdbcUrl(),
                POSTGRES.getUsername(),
                POSTGRES.getPassword());
        Flyway.configure()
                .dataSource(dataSource)
                .locations("classpath:db/migration")
                .load()
                .migrate();

        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        PostgresConfigurationPersistence persistence =
                new PostgresConfigurationPersistence(jdbcTemplate, new ObjectMapper());
        TransactionTemplate transaction = new TransactionTemplate(new DataSourceTransactionManager(dataSource));
        RouteConfig route = RouteConfig.builder()
                .id("persisted-route")
                .pathPattern("/api/persisted")
                .upstreamUrls(List.of("http://localhost:9090/api"))
                .methods(List.of("GET", "POST"))
                .authRequired(true)
                .cacheEnabled(true)
                .cacheTtlSeconds(60)
                .priority(7)
                .build();
        RateLimitRuleConfig rule = new RateLimitRuleConfig("persisted-route", "fixed-window", 12, 30);
        PersistedConfiguration expected = new PersistedConfiguration(
                new ConfigSnapshot(5, List.of(route)),
                Map.of(rule.routeId(), rule));

        transaction.executeWithoutResult(status -> persistence.save(expected));

        PersistedConfiguration actual = persistence.load().orElseThrow();
        assertEquals(expected.snapshot().getVersion(), actual.snapshot().getVersion());
        assertEquals(1, actual.snapshot().getRoutes().size());
        RouteConfig actualRoute = actual.snapshot().getRoutes().get(0);
        assertEquals(route.getId(), actualRoute.getId());
        assertEquals(route.getPathPattern(), actualRoute.getPathPattern());
        assertEquals(route.getUpstreamUrls(), actualRoute.getUpstreamUrls());
        assertEquals(route.getMethods(), actualRoute.getMethods());
        assertEquals(route.isAuthRequired(), actualRoute.isAuthRequired());
        assertEquals(route.isCacheEnabled(), actualRoute.isCacheEnabled());
        assertEquals(route.getCacheTtlSeconds(), actualRoute.getCacheTtlSeconds());
        assertEquals(route.getPriority(), actualRoute.getPriority());
        assertEquals(expected.rateLimitRules(), actual.rateLimitRules());
    }
}
