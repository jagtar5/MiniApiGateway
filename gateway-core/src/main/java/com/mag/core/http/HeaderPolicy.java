package com.mag.core.http;

import java.util.Locale;
import java.util.Set;

/**
 * Shared HTTP header policy for the M-A proxy boundary.
 */
public final class HeaderPolicy {

    private static final Set<String> HOP_BY_HOP_HEADERS = Set.of(
            "connection",
            "keep-alive",
            "proxy-authenticate",
            "proxy-authorization",
            "te",
            "trailer",
            "transfer-encoding",
            "upgrade",
            "content-length");

    private HeaderPolicy() {
    }

    public static boolean isHopByHop(String name) {
        if (name == null) {
            return false;
        }
        return HOP_BY_HOP_HEADERS.contains(name.toLowerCase(Locale.ROOT));
    }
}
