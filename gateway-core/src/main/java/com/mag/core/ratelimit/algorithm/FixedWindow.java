package com.mag.core.ratelimit.algorithm;

import com.mag.core.clock.Clock;
import com.mag.core.ratelimit.RateLimitAlgorithm;
import com.mag.core.ratelimit.RateLimitDecision;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

/**
 * M-B: Identity &amp; Traffic Control — Strategy / Fixed Window algorithm.
 *
 * Counts requests in discrete time windows.
 * Window boundaries are computed from the injected {@link Clock} (no sleeps).
 * Atomic counter updates via {@link ConcurrentHashMap#compute} (MAG-QR-01).
 */
public final class FixedWindow implements RateLimitAlgorithm {

    private record WindowState(long windowId, int count) { }

    private final int limit;
    private final long windowMillis;
    private final Clock clock;
    private final ConcurrentHashMap<String, WindowState> windows = new ConcurrentHashMap<>();

    public FixedWindow(int limit, Duration window, Clock clock) {
        this.limit = requireLimit(limit);
        this.windowMillis = toWindowMillis(window);
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public RateLimitDecision tryAcquire(String key) {
        requireKey(key);
        Instant now = Objects.requireNonNull(clock.now(), "clock.now()");
        long nowMillis = now.toEpochMilli();
        long windowId = Math.floorDiv(nowMillis, windowMillis);
        long elapsedMillis = Math.floorMod(nowMillis, windowMillis);
        AtomicReference<RateLimitDecision> decision = new AtomicReference<>();

        windows.compute(key, (ignored, current) -> {
            WindowState state = current;
            if (state == null || windowId > state.windowId()) {
                state = new WindowState(windowId, 0);
            }

            if (state.count() < limit) {
                decision.set(RateLimitDecision.allowed());
                return new WindowState(state.windowId(), state.count() + 1);
            }

            long retryMillis = windowId < state.windowId()
                    ? windowMillis
                    : windowMillis - elapsedMillis;
            decision.set(RateLimitDecision.denied(ceilSeconds(retryMillis)));
            return state;
        });
        return decision.get();
    }

    private static long toWindowMillis(Duration window) {
        Objects.requireNonNull(window, "window");
        if (window.isNegative() || window.isZero()) {
            throw new IllegalArgumentException("window must be > 0");
        }
        try {
            long millis = window.toMillis();
            if (millis <= 0) {
                throw new IllegalArgumentException("window must be at least 1 millisecond");
            }
            return millis;
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("window is too large", exception);
        }
    }

    private static long ceilSeconds(long millis) {
        long seconds = millis / 1_000;
        if (millis % 1_000 != 0 && seconds < Long.MAX_VALUE) {
            seconds++;
        }
        return Math.max(1L, seconds);
    }

    private static void requireKey(String key) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("key must not be blank");
        }
    }

    private static int requireLimit(int limit) {
        if (limit <= 0) {
            throw new IllegalArgumentException("limit must be > 0");
        }
        return limit;
    }
}
