package com.mag.core.http;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HeaderPolicyTest {

    @Test
    void identifiesStandardHopByHopHeadersCaseInsensitively() {
        assertTrue(HeaderPolicy.isHopByHop("Connection"));
        assertTrue(HeaderPolicy.isHopByHop("TRANSFER-ENCODING"));
        assertTrue(HeaderPolicy.isHopByHop("content-length"));
    }

    @Test
    void preservesEndToEndHeaders() {
        assertFalse(HeaderPolicy.isHopByHop("Content-Type"));
        assertFalse(HeaderPolicy.isHopByHop("X-Request-Id"));
        assertFalse(HeaderPolicy.isHopByHop(null));
    }
}
