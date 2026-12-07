package com.mag.app.upstream;

import com.mag.core.exception.UpstreamTimeoutException;
import com.mag.core.exception.UpstreamUnavailableException;
import com.mag.core.config.RouteConfig;
import com.mag.core.http.HeaderPolicy;
import com.mag.core.model.GatewayRequest;
import com.mag.core.upstream.UpstreamClient;
import com.mag.core.upstream.UpstreamResponse;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * M-A / Integration Scaffolding: Real HTTP Upstream Client.
 *
 * Dispatches requests to upstream HTTP endpoints (e.g., dummy-upstreams on port 9090).
 * Enforces connect and read timeouts, mapping network failures to GatewayExceptions (MAG-QR-03).
 */
public class SimpleHttpUpstreamClient implements UpstreamClient {

    private final HttpClient httpClient;
    private final String defaultBaseUrl;
    private final Duration readTimeout;
    private final ConcurrentHashMap<String, AtomicInteger> upstreamIndexes = new ConcurrentHashMap<>();

    public SimpleHttpUpstreamClient(String defaultBaseUrl, Duration connectTimeout, Duration readTimeout) {
        this.defaultBaseUrl = Objects.requireNonNull(defaultBaseUrl, "defaultBaseUrl");
        this.readTimeout = Objects.requireNonNull(readTimeout, "readTimeout");
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(connectTimeout)
                .build();
    }

    @Override
    public UpstreamResponse execute(GatewayRequest request) {
        Objects.requireNonNull(request, "request");
        return execute(request, resolveTargetUrl(request));
    }

    @Override
    public UpstreamResponse execute(GatewayRequest request, RouteConfig route) {
        Objects.requireNonNull(request, "request");
        Objects.requireNonNull(route, "route");
        List<String> upstreamUrls = route.getUpstreamUrls();
        if (upstreamUrls.isEmpty()) {
            return execute(request);
        }
        int index = Math.floorMod(
                upstreamIndexes.computeIfAbsent(route.getId(), ignored -> new AtomicInteger()).getAndIncrement(),
                upstreamUrls.size());
        return execute(request, appendQueryParameters(upstreamUrls.get(index), request));
    }

    private UpstreamResponse execute(GatewayRequest request, String targetUrl) {
        HttpRequest.Builder reqBuilder = HttpRequest.newBuilder()
                .uri(URI.create(targetUrl))
                .timeout(readTimeout);

        // Forward headers (skipping restricted HTTP/2 pseudo-headers if any)
        for (Map.Entry<String, String> entry : request.getHeaders().entrySet()) {
            String key = entry.getKey();
            if (!isRestrictedHeader(key)) {
                reqBuilder.header(key, entry.getValue());
            }
        }

        // Method
        String method = request.getMethod().toUpperCase(Locale.ROOT);
        byte[] body = request.getBody();
        reqBuilder.method(method, body.length == 0
                ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofByteArray(body));

        try {
            HttpResponse<String> httpResponse = httpClient.send(reqBuilder.build(), HttpResponse.BodyHandlers.ofString());
            UpstreamResponse.Builder respBuilder = UpstreamResponse.builder()
                    .statusCode(httpResponse.statusCode())
                    .body(httpResponse.body() == null ? "" : httpResponse.body());

            httpResponse.headers().map().forEach((k, vList) -> {
                if (vList != null && !vList.isEmpty() && !HeaderPolicy.isHopByHop(k)) {
                    respBuilder.header(k, vList.get(0));
                }
            });

            return respBuilder.build();
        } catch (HttpTimeoutException te) {
            throw new UpstreamTimeoutException("Upstream timed out at " + targetUrl + ": " + te.getMessage(), te);
        } catch (IOException ie) {
            throw new UpstreamUnavailableException("Upstream unavailable at " + targetUrl + ": " + ie.getMessage(), ie);
        } catch (InterruptedException ite) {
            Thread.currentThread().interrupt();
            throw new UpstreamUnavailableException("Upstream request interrupted", ite);
        }
    }

    private String resolveTargetUrl(GatewayRequest request) {
        String path = request.getPath();
        // If path starts with /api/, map to dummy upstream endpoint without /api
        // e.g. /api/fast -> http://localhost:9090/fast
        String subPath = path.startsWith("/api/") ? path.substring(4) : path;
        String base = defaultBaseUrl.endsWith("/") ? defaultBaseUrl.substring(0, defaultBaseUrl.length() - 1) : defaultBaseUrl;
        if (!subPath.startsWith("/")) {
            subPath = "/" + subPath;
        }

        return appendQueryParameters(new StringBuilder(base).append(subPath).toString(), request);
    }

    private String appendQueryParameters(String target, GatewayRequest request) {
        if (request.getQueryParams().isEmpty()) {
            return target;
        }
        StringBuilder result = new StringBuilder(target);
        result.append(target.contains("?") ? "&" : "?");
        boolean first = true;
        for (Map.Entry<String, List<String>> entry : request.getQueryParams().entrySet()) {
            for (String value : entry.getValue()) {
                if (!first) {
                    result.append("&");
                }
                result.append(encodeQueryComponent(entry.getKey()))
                        .append("=")
                        .append(encodeQueryComponent(value));
                first = false;
            }
        }
        return result.toString();
    }

    private String encodeQueryComponent(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private boolean isRestrictedHeader(String name) {
        return "host".equalsIgnoreCase(name)
                || "content-length".equalsIgnoreCase(name)
                || "expect".equalsIgnoreCase(name)
                || HeaderPolicy.isHopByHop(name);
    }
}
