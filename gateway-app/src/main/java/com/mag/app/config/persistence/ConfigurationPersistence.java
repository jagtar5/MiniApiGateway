package com.mag.app.config.persistence;

import java.util.Optional;

public interface ConfigurationPersistence {

    Optional<PersistedConfiguration> load();

    void save(PersistedConfiguration configuration);
}
