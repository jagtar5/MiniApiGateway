package com.mag.app.upstream;

import com.mag.core.exception.UpstreamTimeoutException;
import com.mag.core.exception.UpstreamUnavailableException;
import com.mag.core.config.RouteConfig;
import com.mag.core.filter.GatewayContext;
import com.mag.core.filter.PipelineBuilder;
import com.mag.core.filter.impl.ForwardFilter;
import com.mag.core.model.GatewayRequest;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SimpleHttpUpstreamClientLspContractTest {

    @Test
    void forwardsTheRealHttpClientResponseThroughForwardFilter() throws IOException {
        byte[] responseBody = "local upstream response".getBytes(StandardCharsets.UTF_8);
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/contract", exchange -> {
            exchange.sendResponseHeaders(202, responseBody.length);
            try (OutputStream body = exchange.getResponseBody()) {
                body.write(responseBody);
            }
        });
        server.start();

        try {
            SimpleHttpUpstreamClient client = new SimpleHttpUpstreamClient(
                    "http://127.0.0.1:" + server.getAddress().getPort(),
                    Duration.ofSeconds(2),
                    Duration.ofSeconds(2));
            GatewayContext context = new GatewayContext(GatewayRequest.builder()
                    .method("GET")
                    .path("/contract")
                    .build());
            RouteConfig route = RouteConfig.builder().id("contract").pathPattern("/contract").build();

            new PipelineBuilder(route)
                    .withForward(new ForwardFilter(client))
                    .build()
                    .proceed(context);

            assertEquals(202, context.getResponse().getStatusCode());
            assertEquals("local upstream response", context.getResponse().getBody());
        } finally {
            server.stop(0);
        }
    }

    @Test
    void forwardsConfiguredRouteBodyAndEncodedRepeatedQueryValues() throws IOException {
        AtomicReference<String> capturedMethod = new AtomicReference<>();
        AtomicReference<String> capturedBody = new AtomicReference<>();
        AtomicReference<String> capturedQuery = new AtomicReference<>();
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/target", exchange -> {
            capturedMethod.set(exchange.getRequestMethod());
            capturedBody.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            capturedQuery.set(exchange.getRequestURI().getRawQuery());
            byte[] response = "accepted".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(202, response.length);
            try (OutputStream responseBody = exchange.getResponseBody()) {
                responseBody.write(response);
            }
        });
        server.start();

        try {
            SimpleHttpUpstreamClient client = new SimpleHttpUpstreamClient(
                    "http://127.0.0.1:" + server.getAddress().getPort(),
                    Duration.ofSeconds(2),
                    Duration.ofSeconds(2));
            RouteConfig route = RouteConfig.builder()
                    .id("custom")
                    .pathPattern("/api/custom")
                    .upstreamUrls(List.of("http://127.0.0.1:" + server.getAddress().getPort() + "/target"))
                    .build();
            GatewayRequest request = GatewayRequest.builder()
                    .method("POST")
                    .path("/api/custom")
                    .header("Content-Type", "application/json")
                    .queryParam("tag", "two words")
                    .queryParam("tag", "a&b")
                    .body("{\"ok\":true}".getBytes(StandardCharsets.UTF_8))
                    .build();

            assertEquals(202, client.execute(request, route).getStatusCode());
            assertEquals("POST", capturedMethod.get());
            assertEquals("{\"ok\":true}", capturedBody.get());
            assertEquals("tag=two+words&tag=a%26b", capturedQuery.get());
        } finally {
            server.stop(0);
        }
    }

    @Test
    void balancesRequestsAcrossConfiguredRouteUpstreams() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/first", exchange -> respond(exchange, "first"));
        server.createContext("/second", exchange -> respond(exchange, "second"));
        server.start();

        try {
            SimpleHttpUpstreamClient client = new SimpleHttpUpstreamClient(
                    "http://127.0.0.1:" + server.getAddress().getPort(),
                    Duration.ofSeconds(2),
                    Duration.ofSeconds(2));
            RouteConfig route = RouteConfig.builder()
                    .id("balanced")
                    .pathPattern("/api/balanced")
                    .upstreamUrls(List.of(
                            "http://127.0.0.1:" + server.getAddress().getPort() + "/first",
                            "http://127.0.0.1:" + server.getAddress().getPort() + "/second"))
                    .build();
            GatewayRequest request = GatewayRequest.builder().method("GET").path("/api/balanced").build();

            assertEquals("first", client.execute(request, route).getBody());
            assertEquals("second", client.execute(request, route).getBody());
        } finally {
            server.stop(0);
        }
    }

    private void respond(com.sun.net.httpserver.HttpExchange exchange, String body) throws IOException {
        byte[] response = body.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(200, response.length);
        try (OutputStream responseBody = exchange.getResponseBody()) {
            responseBody.write(response);
        }
    }

    @Test
    void mapsReadTimeoutToUpstreamTimeoutException() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/slow", exchange -> {
            try {
                Thread.sleep(300);
            } catch (InterruptedException interruptedException) {
                Thread.currentThread().interrupt();
            }
            byte[] body = "too late".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, body.length);
            try (OutputStream responseBody = exchange.getResponseBody()) {
                responseBody.write(body);
            }
        });
        server.start();

        try {
            SimpleHttpUpstreamClient client = new SimpleHttpUpstreamClient(
                    "http://127.0.0.1:" + server.getAddress().getPort(),
                    Duration.ofSeconds(1),
                    Duration.ofMillis(50));

            GatewayRequest request = GatewayRequest.builder()
                    .method("GET")
                    .path("/slow")
                    .build();

            UpstreamTimeoutException failure =
                    assertThrows(UpstreamTimeoutException.class, () -> client.execute(request));
            assertEquals(504, failure.getHttpStatus());
        } finally {
            server.stop(0);
        }
    }

    @Test
    void mapsClosedUpstreamToUnavailableException() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        int closedPort = server.getAddress().getPort();
        server.start();
        server.stop(0);

        SimpleHttpUpstreamClient client = new SimpleHttpUpstreamClient(
                "http://127.0.0.1:" + closedPort,
                Duration.ofSeconds(1),
                Duration.ofSeconds(1));

        GatewayRequest request = GatewayRequest.builder()
                .method("GET")
                .path("/contract")
                .build();

        UpstreamUnavailableException failure =
                assertThrows(UpstreamUnavailableException.class, () -> client.execute(request));
        assertEquals(502, failure.getHttpStatus());
    }
}
