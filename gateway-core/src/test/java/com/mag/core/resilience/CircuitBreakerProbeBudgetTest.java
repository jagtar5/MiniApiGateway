package com.mag.core.resilience;

import com.mag.core.clock.FakeClock;
import com.mag.core.resilience.impl.HalfOpenState;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CircuitBreakerProbeBudgetTest {

    @Test
    @DisplayName("Rejected half-open requests do not reduce probe count below zero")
    void rejectedRequestsDoNotOverdrawProbeBudget() {
        FakeClock clock = new FakeClock(Instant.parse("2026-11-21T10:00:00Z"));
        BreakerConfig config = new BreakerConfig(1, Duration.ofSeconds(30), 1);
        CircuitBreaker breaker = new CircuitBreaker(clock, config);
        breaker.onFailure();
        clock.advance(Duration.ofSeconds(30));

        assertTrue(breaker.allowRequest());
        HalfOpenState halfOpen = assertInstanceOf(HalfOpenState.class, breaker.getState());
        assertFalse(breaker.allowRequest());
        assertFalse(breaker.allowRequest());

        assertEquals(0, halfOpen.getProbesRemaining());
    }

    @Test
    @DisplayName("Concurrent half-open requests cannot overdraw the configured probe budget")
    void concurrentRequestsRespectProbeBudget() throws InterruptedException, ExecutionException {
        int configuredProbes = 3;
        FakeClock clock = new FakeClock(Instant.parse("2026-11-21T10:00:00Z"));
        BreakerConfig config = new BreakerConfig(1, Duration.ofSeconds(30), configuredProbes);
        CircuitBreaker breaker = new CircuitBreaker(clock, config);
        breaker.onFailure();
        clock.advance(Duration.ofSeconds(30));

        assertTrue(breaker.allowRequest());
        HalfOpenState halfOpen = assertInstanceOf(HalfOpenState.class, breaker.getState());

        int threadCount = 20;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Future<Boolean>> futures = new ArrayList<>(threadCount);
        try {
            for (int i = 0; i < threadCount; i++) {
                futures.add(executor.submit(() -> {
                    startLatch.await();
                    return breaker.allowRequest();
                }));
            }
            startLatch.countDown();

            int additionalAllowed = 0;
            for (Future<Boolean> future : futures) {
                if (future.get()) {
                    additionalAllowed++;
                }
            }

            assertEquals(configuredProbes - 1, additionalAllowed);
            assertEquals(0, halfOpen.getProbesRemaining());
            assertFalse(breaker.allowRequest());
            assertEquals(0, halfOpen.getProbesRemaining());
        } finally {
            executor.shutdownNow();
        }
    }
}
