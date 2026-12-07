package com.mag.core.ratelimit.algorithm;

import com.mag.core.clock.FakeClock;
import com.mag.core.ratelimit.RateLimitAlgorithm;
import com.mag.core.ratelimit.RateLimitDecision;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RateLimitAlgorithmBehaviorTest {

    private static final int LIMIT = 5;
    private static final Instant START = Instant.parse("2026-11-22T00:00:00Z");

    @Test
    void tokenBucketRefillsFractionallyAndReportsRetryTime() {
        FakeClock clock = new FakeClock(START);
        TokenBucket algorithm = new TokenBucket(1, 2.0, clock);

        assertTrue(algorithm.tryAcquire("client").isAllowed());
        RateLimitDecision denied = algorithm.tryAcquire("client");
        assertFalse(denied.isAllowed());
        assertEquals(1, denied.getRetryAfterSeconds());

        clock.advance(Duration.ofMillis(499));
        assertFalse(algorithm.tryAcquire("client").isAllowed());
        clock.advance(Duration.ofMillis(1));
        assertTrue(algorithm.tryAcquire("client").isAllowed());
    }

    @Test
    void fixedWindowResetsAtItsBoundaryAndReportsRemainingTime() {
        FakeClock clock = new FakeClock(START);
        FixedWindow algorithm = new FixedWindow(1, Duration.ofMinutes(1), clock);

        assertTrue(algorithm.tryAcquire("client").isAllowed());
        assertEquals(60, algorithm.tryAcquire("client").getRetryAfterSeconds());

        clock.advance(Duration.ofSeconds(59));
        assertEquals(1, algorithm.tryAcquire("client").getRetryAfterSeconds());
        clock.advance(Duration.ofSeconds(1));
        assertTrue(algorithm.tryAcquire("client").isAllowed());
    }

    @Test
    void slidingWindowSmoothsTheBoundaryAndReportsWhenCapacityReturns() {
        FakeClock clock = new FakeClock(START);
        SlidingWindowCounter algorithm = new SlidingWindowCounter(
                LIMIT, Duration.ofMinutes(1), clock);

        for (int attempt = 0; attempt < LIMIT; attempt++) {
            assertTrue(algorithm.tryAcquire("client").isAllowed());
        }

        clock.advance(Duration.ofMinutes(1));
        RateLimitDecision denied = algorithm.tryAcquire("client");
        assertFalse(denied.isAllowed());
        assertEquals(12, denied.getRetryAfterSeconds());

        clock.advance(Duration.ofSeconds(12));
        assertTrue(algorithm.tryAcquire("client").isAllowed());
    }

    @Test
    void algorithmsRejectInvalidConfigurationAndKeys() {
        FakeClock clock = new FakeClock(START);

        assertThrows(IllegalArgumentException.class, () -> new TokenBucket(0, 1.0, clock));
        assertThrows(IllegalArgumentException.class, () -> new TokenBucket(1, Double.NaN, clock));
        assertThrows(IllegalArgumentException.class,
                () -> new FixedWindow(0, Duration.ofSeconds(1), clock));
        assertThrows(IllegalArgumentException.class,
                () -> new FixedWindow(1, Duration.ofNanos(1), clock));
        assertThrows(IllegalArgumentException.class,
                () -> new SlidingWindowCounter(0, Duration.ofSeconds(1), clock));
        assertThrows(IllegalArgumentException.class,
                () -> new SlidingWindowCounter(1, Duration.ofNanos(1), clock));

        RateLimitAlgorithm algorithm = new TokenBucket(1, 1.0, clock);
        assertThrows(IllegalArgumentException.class, () -> algorithm.tryAcquire(null));
        assertThrows(IllegalArgumentException.class, () -> algorithm.tryAcquire(" "));
    }

    @ParameterizedTest(name = "{0} remains atomic under concurrent requests")
    @MethodSource("limitedAlgorithms")
    void concurrentRequestsDoNotExceedTheLimit(
            String name, Function<FakeClock, RateLimitAlgorithm> algorithmFactory) throws Exception {
        RateLimitAlgorithm algorithm = algorithmFactory.apply(new FakeClock(START));
        ExecutorService executor = Executors.newFixedThreadPool(8);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Integer>> results = new ArrayList<>();

        try {
            for (int worker = 0; worker < 20; worker++) {
                results.add(executor.submit(() -> {
                    start.await();
                    int allowed = 0;
                    for (int attempt = 0; attempt < LIMIT; attempt++) {
                        if (algorithm.tryAcquire(name).isAllowed()) {
                            allowed++;
                        }
                    }
                    return allowed;
                }));
            }

            start.countDown();
            int totalAllowed = 0;
            for (Future<Integer> result : results) {
                totalAllowed += result.get(5, TimeUnit.SECONDS);
            }
            assertEquals(LIMIT, totalAllowed, name);
        } finally {
            executor.shutdownNow();
        }
    }

    private static Stream<Arguments> limitedAlgorithms() {
        return Stream.of(
                Arguments.of("TokenBucket",
                        (Function<FakeClock, RateLimitAlgorithm>) clock ->
                                new TokenBucket(LIMIT, 1.0, clock)),
                Arguments.of("FixedWindow",
                        (Function<FakeClock, RateLimitAlgorithm>) clock ->
                                new FixedWindow(LIMIT, Duration.ofMinutes(1), clock)),
                Arguments.of("SlidingWindowCounter",
                        (Function<FakeClock, RateLimitAlgorithm>) clock ->
                                new SlidingWindowCounter(LIMIT, Duration.ofMinutes(1), clock)));
    }
}
