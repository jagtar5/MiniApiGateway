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
 * M-B: Identity &amp; Traffic Control — Strategy / Sliding Window Counter algorithm.
 *
 * Smooths the fixed-window boundary burst by weighting the previous window's count.
 * Atomic counter updates via {@link ConcurrentHashMap#compute} (MAG-QR-01).
 * Time from injected {@link Clock}.
 */
public final class SlidingWindowCounter implements RateLimitAlgorithm {

    private record Counts(long windowId, int current, int previous) { }

    private final int limit;
    private final long windowMillis;
    private final Clock clock;
    private final ConcurrentHashMap<String, Counts> counts = new ConcurrentHashMap<>();

    public SlidingWindowCounter(int limit, Duration window, Clock clock) {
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

        counts.compute(key, (ignored, previousState) -> {
            long stateWindowId = windowId;
            int current = 0;
            int previous = 0;
            long stateElapsedMillis = elapsedMillis;

            if (previousState != null) {
                if (windowId > previousState.windowId()) {
                    if (previousState.windowId() < Long.MAX_VALUE
                            && windowId == previousState.windowId() + 1) {
                        previous = previousState.current();
                    }
                } else {
                    stateWindowId = previousState.windowId();
                    current = previousState.current();
                    previous = previousState.previous();
                    if (windowId < previousState.windowId()) {
                        stateElapsedMillis = 0;
                    }
                }
            }

            double elapsedFraction = (double) stateElapsedMillis / windowMillis;
            double estimatedCount = previous * (1.0 - elapsedFraction) + current;
            if (estimatedCount + 1.0 <= limit) {
                decision.set(RateLimitDecision.allowed());
                return new Counts(stateWindowId, current + 1, previous);
            }

            long retryMillis = retryAfterMillis(current, previous, stateElapsedMillis);
            decision.set(RateLimitDecision.denied(ceilSeconds(retryMillis)));
            return new Counts(stateWindowId, current, previous);
        });
        return decision.get();
    }

    private long retryAfterMillis(int current, int previous, long elapsedMillis) {
        if (current < limit && previous > 0) {
            double maximumPreviousContribution = limit - current - 1.0;
            double requiredFraction = 1.0 - maximumPreviousContribution / previous;
            long requiredElapsedMillis = (long) Math.ceil(windowMillis * requiredFraction);
            return Math.max(1L, requiredElapsedMillis - elapsedMillis);
        }

        long untilBoundary = windowMillis - elapsedMillis;
        long nextWindowDelay = (long) Math.ceil((double) windowMillis / current);
        return saturatingAdd(untilBoundary, nextWindowDelay);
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

    private static long saturatingAdd(long left, long right) {
        if (Long.MAX_VALUE - left < right) {
            return Long.MAX_VALUE;
        }
        return left + right;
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
