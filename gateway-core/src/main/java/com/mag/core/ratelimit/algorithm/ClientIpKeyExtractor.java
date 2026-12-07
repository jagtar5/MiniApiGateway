package com.mag.core.ratelimit.algorithm;

import com.mag.core.filter.GatewayContext;
import com.mag.core.filter.impl.RateLimitFilter;
import com.mag.core.ratelimit.KeyExtractor;

import java.util.Map;

/**
 * M-B: Identity &amp; Traffic Control — Strategy / Key Extraction
 *
 * Extracts the client's IP address as the rate-limit key.
 * Forwarded addresses are only trusted when explicitly enabled for a trusted proxy.
 */
public class ClientIpKeyExtractor implements KeyExtractor {

    /** Header added by load balancers / proxies. */
    private static final String X_FORWARDED_FOR = "X-Forwarded-For";

    private final boolean trustForwardedFor;

    public ClientIpKeyExtractor() {
        this(false);
    }

    public ClientIpKeyExtractor(boolean trustForwardedFor) {
        this.trustForwardedFor = trustForwardedFor;
    }

    @Override
    public String extract(GatewayContext ctx) {
        if (trustForwardedFor) {
            for (Map.Entry<String, String> header : ctx.getRequest().getHeaders().entrySet()) {
                if (X_FORWARDED_FOR.equalsIgnoreCase(header.getKey())
                        && header.getValue() != null
                        && !header.getValue().isBlank()) {
                    String forwardedAddress = header.getValue().split(",", 2)[0].trim();
                    if (!forwardedAddress.isEmpty()) {
                        return "ip:" + forwardedAddress;
                    }
                }
            }
        }

        Object remoteAddress = ctx.getAttribute(RateLimitFilter.REMOTE_ADDRESS_ATTRIBUTE);
        if (remoteAddress instanceof String value && !value.isBlank()) {
            return "ip:" + value.trim();
        }
        return null;
    }
}
