package com.example.configchangetracker.domain.dao;

import com.example.configchangetracker.application.dto.ConfigChangeFilter;
import com.example.configchangetracker.domain.model.ConfigChange;

import java.util.List;
import java.util.Optional;

public interface ConfigChangeDao {
  void deleteAll();

  ConfigChange save(ConfigChange change);

  Optional<ConfigChange> findById(Long id);

  List<ConfigChange> findByFilter(ConfigChangeFilter filter);
}
