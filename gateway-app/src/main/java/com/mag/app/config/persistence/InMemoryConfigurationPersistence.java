package com.mag.app.config.persistence;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

@Component
@Profile("mock")
public class InMemoryConfigurationPersistence implements ConfigurationPersistence {

    private final AtomicReference<PersistedConfiguration> current = new AtomicReference<>();

    @Override
    public Optional<PersistedConfiguration> load() {
        return Optional.ofNullable(current.get());
    }

    @Override
    public void save(PersistedConfiguration configuration) {
        current.set(configuration);
    }
}
