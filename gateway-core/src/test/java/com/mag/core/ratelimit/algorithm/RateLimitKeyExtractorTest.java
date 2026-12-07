package com.mag.core.ratelimit.algorithm;

import com.mag.core.exception.AuthenticationException;
import com.mag.core.filter.GatewayContext;
import com.mag.core.filter.impl.RateLimitFilter;
import com.mag.core.model.GatewayRequest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RateLimitKeyExtractorTest {

    @Test
    void jwtSubjectExtractorRequiresVerifiedNonBlankSubject() {
        GatewayContext context = newContext();
        context.setAttribute(JwtSubjectKeyExtractor.ATTR_JWT_SUBJECT, "user-17");

        assertEquals("sub:user-17", new JwtSubjectKeyExtractor().extract(context));
        assertThrows(AuthenticationException.class, () -> new JwtSubjectKeyExtractor().extract(newContext()));
    }

    @Test
    void clientIpExtractorIgnoresForwardedHeadersUnlessTrusted() {
        GatewayContext context = newContext("X-Forwarded-For", "203.0.113.9");
        context.setAttribute(RateLimitFilter.REMOTE_ADDRESS_ATTRIBUTE, "192.0.2.4");

        assertEquals("ip:192.0.2.4", new ClientIpKeyExtractor().extract(context));
        assertEquals("ip:203.0.113.9", new ClientIpKeyExtractor(true).extract(context));
    }

    @Test
    void trustedClientIpExtractorUsesFirstForwardedAddressAndFallsBackToRemote() {
        GatewayContext forwarded = newContext("x-forwarded-for", "203.0.113.9, 192.0.2.4");
        assertEquals("ip:203.0.113.9", new ClientIpKeyExtractor(true).extract(forwarded));

        GatewayContext direct = newContext("X-Forwarded-For", " ");
        direct.setAttribute(RateLimitFilter.REMOTE_ADDRESS_ATTRIBUTE, "192.0.2.4");
        assertEquals("ip:192.0.2.4", new ClientIpKeyExtractor(true).extract(direct));
    }

    private static GatewayContext newContext() {
        return newContext(null, null);
    }

    private static GatewayContext newContext(String headerName, String headerValue) {
        GatewayRequest.Builder request = GatewayRequest.builder().method("GET").path("/");
        if (headerName != null) {
            request.header(headerName, headerValue);
        }
        return new GatewayContext(request.build());
    }
}
