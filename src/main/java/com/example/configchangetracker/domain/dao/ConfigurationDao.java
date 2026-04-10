package com.example.configchangetracker.domain.dao;

import com.example.configchangetracker.domain.model.Configuration;

import java.util.Optional;

public interface ConfigurationDao {
  Optional<Configuration> get();
  void save(Configuration configuration);
}
