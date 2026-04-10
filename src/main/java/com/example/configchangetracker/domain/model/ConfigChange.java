package com.example.configchangetracker.domain.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ConfigChange {
  private Long id;
  private ChangeType operation;
  private String key;
  private String oldValue;
  private String newValue;
  private String actor;
  private LocalDateTime createdAt;

  public void validate() {
    if (operation == null) {
      throw new IllegalStateException("Operation is required");
    }
    if (key == null || key.isBlank()) {
      throw new IllegalStateException("Key is required");
    }
    if (actor == null || actor.isBlank()) {
      throw new IllegalStateException("Actor is required");
    }
  }
}
