package com.example.configchangetracker.application.dto;

import com.example.configchangetracker.domain.model.ConfigChange;

import java.time.LocalDate;

public record ConfigChangeDto(
  Long id,
  String operation,
  String key,
  LocalDate createdAt
) {

  public static ConfigChangeDto fromDomainModel(ConfigChange configChange) {
    return new ConfigChangeDto(configChange.getId(), configChange.getOperation().name(), configChange.getKey(),
      configChange.getCreatedAt().toLocalDate());
  }
}
