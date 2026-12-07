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
 * M-B: Identity &amp; Traffic Control — Strategy / Token Bucket algorithm.
 *
 * Refills tokens at a constant rate; bursts up to {@code capacity}.
 * Per-key state is updated atomically via {@link ConcurrentHashMap#compute}
 * to avoid check-then-act races (MAG-QR-01).
 *
 * Time comes from the injected {@link Clock}, never from {@code System.currentTimeMillis()}
 * so tests are deterministic (MAG-QR-10, R6).
 */
public final class TokenBucket implements RateLimitAlgorithm {

    private record Bucket(double tokens, Instant lastRefillAt) { }

    private final int capacity;
    private final double refillRatePerSecond;
    private final Clock clock;
    private final ConcurrentHashMap<String, Bucket> buckets = new ConcurrentHashMap<>();

    public TokenBucket(int capacity, double refillRatePerSecond, Clock clock) {
        this.capacity = requireCapacity(capacity);
        this.refillRatePerSecond = requireRefillRate(refillRatePerSecond);
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    @Override
    public RateLimitDecision tryAcquire(String key) {
        requireKey(key);
        Instant now = Objects.requireNonNull(clock.now(), "clock.now()");
        AtomicReference<RateLimitDecision> decision = new AtomicReference<>();

        buckets.compute(key, (ignored, bucket) -> {
            double tokens = capacity;
            Instant lastRefillAt = now;
            if (bucket != null) {
                double elapsedSeconds = elapsedSeconds(bucket.lastRefillAt(), now);
                tokens = Math.min(capacity, bucket.tokens() + elapsedSeconds * refillRatePerSecond);
                if (now.isBefore(bucket.lastRefillAt())) {
                    lastRefillAt = bucket.lastRefillAt();
                }
            }

            if (tokens >= 1.0) {
                decision.set(RateLimitDecision.allowed());
                return new Bucket(tokens - 1.0, lastRefillAt);
            }

            decision.set(RateLimitDecision.denied(retryAfterSeconds(tokens)));
            return new Bucket(tokens, lastRefillAt);
        });
        return decision.get();
    }

    private static double elapsedSeconds(Instant previous, Instant now) {
        if (!now.isAfter(previous)) {
            return 0.0;
        }
        Duration elapsed = Duration.between(previous, now);
        return elapsed.getSeconds() + elapsed.getNano() / 1_000_000_000.0;
    }

    private long retryAfterSeconds(double tokens) {
        double seconds = (1.0 - tokens) / refillRatePerSecond;
        if (!Double.isFinite(seconds) || seconds >= Long.MAX_VALUE) {
            return Long.MAX_VALUE;
        }
        return Math.max(1L, (long) Math.ceil(seconds));
    }

    private static void requireKey(String key) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("key must not be blank");
        }
    }

    private static int requireCapacity(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be > 0");
        }
        return capacity;
    }

    private static double requireRefillRate(double refillRatePerSecond) {
        if (!Double.isFinite(refillRatePerSecond) || refillRatePerSecond <= 0.0) {
            throw new IllegalArgumentException("refillRatePerSecond must be finite and > 0");
        }
        return refillRatePerSecond;
    }
}
