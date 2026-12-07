package com.mag.app.config.persistence;

import com.mag.core.config.ConfigSnapshot;
import com.mag.gateway.config.RateLimitRuleConfig;

import java.util.Map;
import java.util.Objects;

public record PersistedConfiguration(
        ConfigSnapshot snapshot,
        Map<String, RateLimitRuleConfig> rateLimitRules) {

    public PersistedConfiguration {
        Objects.requireNonNull(snapshot, "snapshot must not be null");
        rateLimitRules = Map.copyOf(Objects.requireNonNull(rateLimitRules, "rateLimitRules must not be null"));
    }
}
