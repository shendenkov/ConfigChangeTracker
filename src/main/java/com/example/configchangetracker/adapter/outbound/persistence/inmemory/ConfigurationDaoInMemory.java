package com.example.configchangetracker.adapter.outbound.persistence.inmemory;

import com.example.configchangetracker.domain.dao.ConfigurationDao;
import com.example.configchangetracker.domain.model.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

@Repository
@Profile({"dev", "test"})
public class ConfigurationDaoInMemory implements ConfigurationDao {
  private final AtomicReference<Configuration> configuration = new AtomicReference<>(new Configuration());

  @Override
  public Optional<Configuration> get() {
    return Optional.ofNullable(configuration.get());
  }

  @Override
  public void save(Configuration configuration) {
    this.configuration.set(configuration);
  }
}
