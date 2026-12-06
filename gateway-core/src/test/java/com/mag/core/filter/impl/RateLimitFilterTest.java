package com.mag.core.filter.impl;

import com.mag.core.config.RouteConfig;
import com.mag.core.filter.FilterChain;
import com.mag.core.filter.GatewayContext;
import com.mag.core.filter.GatewayFilter;
import com.mag.core.filter.PipelineBuilder;
import com.mag.core.model.GatewayRequest;
import com.mag.gateway.ratelimit.ClientIpKeyExtractor;
import com.mag.gateway.ratelimit.JwtSubjectKeyExtractor;
import com.mag.gateway.ratelimit.RateLimitConfig;
import com.mag.gateway.ratelimit.RateLimitGuard;
import com.mag.gateway.ratelimit.RateLimiterFactory;
import com.mag.gateway.ratelimit.RateLimiterRegistry;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RateLimitFilterTest {

    private static final String ROUTE_ID = "route";

    @Test
    void allowsRequestsWithoutARuleAndContinuesTheChain() {
        AtomicBoolean forwarded = new AtomicBoolean();
        GatewayContext context = context();

        filter(Map.of()).doFilter(context, chain(forwarded));

        assertTrue(forwarded.get());
        assertFalse(context.isShortCircuited());
    }

    @Test
    void returns429AndShortCircuitsAfterTheConfiguredLimit() {
        AtomicBoolean forwarded = new AtomicBoolean();
        GatewayContext first = context();
        GatewayContext second = context();
        RateLimitFilter filter = filter(Map.of(ROUTE_ID, new RateLimitConfig(
                RateLimiterFactory.FIXED_WINDOW, 1, Duration.ofMinutes(1))));

        filter.doFilter(first, chain(forwarded));
        assertTrue(forwarded.get());

        forwarded.set(false);
        filter.doFilter(second, chain(forwarded));

        assertFalse(forwarded.get());
        assertTrue(second.isShortCircuited());
        assertEquals(429, second.getResponse().getStatusCode());
        assertEquals("1", second.getResponse().getHeader("Retry-After"));
    }

    @Test
    void rejectsContextWithoutRouteId() {
        GatewayContext context = context();
        context.setAttribute(RateLimitFilter.ROUTE_ID_ATTRIBUTE, null);
        FilterChain chain = chain(new AtomicBoolean());

        assertThrows(IllegalStateException.class, () -> filter(Map.of()).doFilter(context, chain));
    }

    @Test
    void rejectsBlankRouteId() {
        GatewayContext context = context();
        context.setAttribute(RateLimitFilter.ROUTE_ID_ATTRIBUTE, " ");
        FilterChain chain = chain(new AtomicBoolean());

        assertThrows(IllegalStateException.class, () -> filter(Map.of()).doFilter(context, chain));
    }

    @Test
    void rejectsContextWithoutAuthenticationState() {
        GatewayContext context = context();
        context.setAttribute(RateLimitFilter.AUTH_REQUIRED_ATTRIBUTE, null);

        assertThrows(IllegalStateException.class,
                () -> filter(Map.of()).doFilter(context, chain(new AtomicBoolean())));
    }

    @Test
    void ignoresUnverifiedJwtSubjectForPublicRouteRateLimits() {
        RateLimitFilter filter = filter(Map.of(ROUTE_ID, new RateLimitConfig(
                RateLimiterFactory.FIXED_WINDOW, 1, Duration.ofMinutes(1))));
        GatewayContext first = contextWithAuthorization(
                "Bearer eyJhbGciOiJub25lIn0.eyJzdWIiOiJhbGljZSJ9.x");
        GatewayContext second = contextWithAuthorization(
                "Bearer eyJhbGciOiJub25lIn0.eyJzdWIiOiJib2IifQ.x");
        AtomicBoolean forwarded = new AtomicBoolean();

        filter.doFilter(first, chain(forwarded));
        forwarded.set(false);
        filter.doFilter(second, chain(forwarded));

        assertTrue(second.isShortCircuited());
        assertEquals(429, second.getResponse().getStatusCode());
        assertFalse(forwarded.get());
    }

    @Test
    void usesJwtSubjectForAuthRequiredRouteRateLimits() {
        RateLimitFilter filter = filter(Map.of(ROUTE_ID, new RateLimitConfig(
                RateLimiterFactory.FIXED_WINDOW, 1, Duration.ofMinutes(1))));
        GatewayContext alice = contextWithAuthorization(
                "Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhbGljZSJ9.x");
        GatewayContext bob = contextWithAuthorization(
                "Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJib2IifQ.x");
        alice.setAttribute(RateLimitFilter.AUTH_REQUIRED_ATTRIBUTE, true);
        bob.setAttribute(RateLimitFilter.AUTH_REQUIRED_ATTRIBUTE, true);
        AtomicBoolean forwarded = new AtomicBoolean();

        filter.doFilter(alice, chain(forwarded));
        forwarded.set(false);
        filter.doFilter(bob, chain(forwarded));

        assertTrue(forwarded.get());
        assertFalse(bob.isShortCircuited());
    }

    private static FilterChain chain(AtomicBoolean forwarded) {
        GatewayFilter terminal = (context, chain) -> forwarded.set(true);
        RouteConfig route = RouteConfig.builder().id(ROUTE_ID).pathPattern("/resource").build();
        return new PipelineBuilder(route).withForward(terminal).build();
    }

    private static RateLimitFilter filter(Map<String, RateLimitConfig> rules) {
        RateLimiterRegistry registry = new RateLimiterRegistry(
                RateLimiterFactory.withDefaults(), Clock.systemUTC());
        registry.replaceAll(rules);
        RateLimitGuard guard = new RateLimitGuard(
                new JwtSubjectKeyExtractor(), new ClientIpKeyExtractor(), registry);
        return new RateLimitFilter(guard);
    }

    private static GatewayContext context() {
        return contextWithAuthorization(null);
    }

    private static GatewayContext contextWithAuthorization(String authorization) {
        GatewayRequest.Builder request = GatewayRequest.builder()
                .method("GET")
                .path("/resource");
        if (authorization != null) {
            request.header("Authorization", authorization);
        }
        GatewayContext context = new GatewayContext(request.build());
        context.setAttribute(RateLimitFilter.ROUTE_ID_ATTRIBUTE, ROUTE_ID);
        context.setAttribute(RateLimitFilter.REMOTE_ADDRESS_ATTRIBUTE, "192.0.2.1");
        context.setAttribute(RateLimitFilter.AUTH_REQUIRED_ATTRIBUTE, false);
        return context;
    }
}
