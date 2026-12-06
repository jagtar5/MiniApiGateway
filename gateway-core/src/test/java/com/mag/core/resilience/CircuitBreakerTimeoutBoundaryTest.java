package com.mag.core.resilience;

import com.mag.core.clock.FakeClock;
import com.mag.core.resilience.impl.HalfOpenState;
import com.mag.core.resilience.impl.OpenState;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CircuitBreakerTimeoutBoundaryTest {

    @Test
    @DisplayName("Circuit rejects immediately before open timeout and admits a probe at the boundary")
    void openTimeoutBoundaryControlsHalfOpenTransition() {
        Duration openDuration = Duration.ofSeconds(30);
        FakeClock clock = new FakeClock(Instant.parse("2026-11-21T10:00:00Z"));
        CircuitBreaker breaker = new CircuitBreaker(
                clock, new BreakerConfig(1, openDuration, 2));
        breaker.onFailure();

        clock.advance(openDuration.minusNanos(1));
        assertFalse(breaker.allowRequest());
        assertInstanceOf(OpenState.class, breaker.getState());

        clock.advance(Duration.ofNanos(1));
        assertTrue(breaker.allowRequest());
        assertInstanceOf(HalfOpenState.class, breaker.getState());
    }
}
