package com.mag.core.filter.impl;

import com.mag.core.filter.FilterChain;
import com.mag.core.filter.GatewayContext;
import com.mag.core.filter.GatewayFilter;
import com.mag.core.model.GatewayResponse;
import com.mag.gateway.ratelimit.RateLimitGuard;
import com.mag.gateway.ratelimit.RequestView;

import java.util.Map;
import java.util.Objects;

/**
 * M-B: Identity &amp; Traffic Control
 *
 * SRP: enforces rate limits for the current client key only.
 * Delegates key extraction and limiter selection to {@link RateLimitGuard}.
 * On limit exceeded, short-circuits the chain with 429 + Retry-After (MAG-FR-02).
 */
public class RateLimitFilter implements GatewayFilter {

    public static final String ROUTE_ID_ATTRIBUTE = RateLimitFilter.class.getName() + ".routeId";
    public static final String REMOTE_ADDRESS_ATTRIBUTE = RateLimitFilter.class.getName() + ".remoteAddress";
    public static final String AUTH_REQUIRED_ATTRIBUTE = RateLimitFilter.class.getName() + ".authRequired";

    private final RateLimitGuard rateLimitGuard;

    public RateLimitFilter(RateLimitGuard rateLimitGuard) {
        this.rateLimitGuard = Objects.requireNonNull(rateLimitGuard);
    }

    @Override
    public void doFilter(GatewayContext ctx, FilterChain chain) {
        String routeId = ctx.getAttribute(ROUTE_ID_ATTRIBUTE);
        if (routeId == null) {
            throw new IllegalStateException("rate-limit route ID is missing from gateway context");
        }
        if (routeId.isBlank()) {
            throw new IllegalStateException("rate-limit route ID is missing from gateway context");
        }

        Boolean authRequired = ctx.getAttribute(AUTH_REQUIRED_ATTRIBUTE);
        if (authRequired == null) {
            throw new IllegalStateException("rate-limit authentication state is missing from gateway context");
        }
        String remoteAddress = ctx.getAttribute(REMOTE_ADDRESS_ATTRIBUTE);
        Map<String, String> headers = authRequired ? ctx.getRequest().getHeaders() : Map.of();
        RequestView request = new RequestView(headers, remoteAddress);
        RateLimitGuard.Result result = rateLimitGuard.check(request, routeId);
        if (!result.allowed()) {
            ctx.shortCircuit(GatewayResponse.tooManyRequests(1));
            return;
        }
        chain.proceed(ctx);
    }
}
