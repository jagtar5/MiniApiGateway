package com.mag.app.servlet;

import com.mag.app.config.AtomicConfigStore;
import com.mag.app.metrics.GatewayMetrics;
import com.mag.core.auth.TokenVerifier;
import com.mag.core.config.ConfigSnapshot;
import com.mag.core.config.RouteConfig;
import com.mag.core.model.GatewayRequest;
import com.mag.core.upstream.UpstreamClient;
import com.mag.core.upstream.UpstreamResponse;
import com.mag.gateway.ratelimit.ClientIpKeyExtractor;
import com.mag.gateway.ratelimit.RateLimitGuard;
import com.mag.gateway.ratelimit.RateLimiterFactory;
import com.mag.gateway.ratelimit.RateLimiterRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.io.IOException;
import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GatewayServletEntryPointTest {

    @Test
    void forwardsRequestBodyAndRepeatedQueryValues() throws IOException {
        RouteConfig route = route("write", "/api/write", 1, List.of("POST"));
        AtomicReference<GatewayRequest> forwardedRequest = new AtomicReference<>();
        AtomicReference<RouteConfig> forwardedRoute = new AtomicReference<>();
        UpstreamClient upstream = new UpstreamClient() {
            @Override
            public UpstreamResponse execute(GatewayRequest request) {
                throw new AssertionError("Route-aware execution should be used");
            }

            @Override
            public UpstreamResponse execute(GatewayRequest request, RouteConfig selectedRoute) {
                forwardedRequest.set(request);
                forwardedRoute.set(selectedRoute);
                return UpstreamResponse.builder().statusCode(201).body("created").build();
            }
        };
        GatewayServletEntryPoint entryPoint = entryPoint(List.of(route), upstream);
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/write");
        request.setRequestURI("/api/write");
        request.setContent("{\"name\":\"item\"}".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        request.addHeader("Content-Type", "application/json");
        request.setQueryString("tag=two+words&tag=a%26b");
        MockHttpServletResponse response = new MockHttpServletResponse();

        entryPoint.handle(request, response);

        assertEquals(201, response.getStatus());
        assertEquals(route, forwardedRoute.get());
        assertEquals("{\"name\":\"item\"}",
                new String(forwardedRequest.get().getBody(), java.nio.charset.StandardCharsets.UTF_8));
        assertEquals(Map.of("tag", List.of("two words", "a&b")), forwardedRequest.get().getQueryParams());
    }

    @Test
    void rejectsMalformedPercentEncodingInQuery() throws IOException {
        GatewayServletEntryPoint entryPoint = entryPoint(
                List.of(route("read", "/api/read", 1, List.of("GET"))),
                new UpstreamClient() {
                    @Override
                    public UpstreamResponse execute(GatewayRequest request) {
                        throw new AssertionError("Malformed requests must not reach upstream");
                    }
                });
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/read");
        request.setRequestURI("/api/read");
        request.setQueryString("name=%ZZ");
        MockHttpServletResponse response = new MockHttpServletResponse();

        entryPoint.handle(request, response);

        assertEquals(400, response.getStatus());
        assertEquals("{\"error\":\"400 Bad Request: malformed query string\"}", response.getContentAsString());
    }

    @Test
    void choosesHighestPriorityAndRequiresWildcardSegmentBoundaries() throws IOException {
        RouteConfig general = route("general", "/api/**", 1, List.of());
        RouteConfig tree = route("tree", "/api/items/**", 5, List.of());
        RouteConfig oneSegment = route("one-segment", "/api/items/*", 10, List.of());
        AtomicReference<String> selectedRoute = new AtomicReference<>();
        UpstreamClient upstream = new UpstreamClient() {
            @Override
            public UpstreamResponse execute(GatewayRequest request) {
                throw new AssertionError("Route-aware execution should be used");
            }

            @Override
            public UpstreamResponse execute(GatewayRequest request, RouteConfig route) {
                selectedRoute.set(route.getId());
                return UpstreamResponse.builder().statusCode(200).body(route.getId()).build();
            }
        };
        GatewayServletEntryPoint entryPoint = entryPoint(List.of(general, tree, oneSegment), upstream);

        assertEquals("one-segment", requestRoute(entryPoint, "/api/items/123"));
        assertEquals("tree", requestRoute(entryPoint, "/api/items/123/sub"));
        assertEquals("general", requestRoute(entryPoint, "/api/itemsXYZ"));
    }

    private String requestRoute(GatewayServletEntryPoint entryPoint, String path) throws IOException {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", path);
        request.setRequestURI(path);
        MockHttpServletResponse response = new MockHttpServletResponse();

        entryPoint.handle(request, response);

        return response.getContentAsString();
    }

    private GatewayServletEntryPoint entryPoint(List<RouteConfig> routes, UpstreamClient upstream) {
        AtomicConfigStore store = new AtomicConfigStore();
        store.publish(new ConfigSnapshot(1, routes));
        RateLimitGuard guard = new RateLimitGuard(
                new ClientIpKeyExtractor(),
                null,
                new RateLimiterRegistry(RateLimiterFactory.withDefaults(), Clock.systemUTC()));
        TokenVerifier tokenVerifier = token -> Map.of();
        return new GatewayServletEntryPoint(upstream, store, new GatewayMetrics(), tokenVerifier, guard);
    }

    private RouteConfig route(String id, String path, int priority, List<String> methods) {
        return RouteConfig.builder()
                .id(id)
                .pathPattern(path)
                .upstreamUrls(List.of("http://localhost/" + id))
                .methods(methods)
                .priority(priority)
                .build();
    }
}
