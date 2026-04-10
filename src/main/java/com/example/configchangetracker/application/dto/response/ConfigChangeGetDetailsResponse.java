package com.example.configchangetracker.application.dto.response;

import java.time.LocalDateTime;

public record ConfigChangeGetDetailsResponse(
  Long id,
  String operation,
  String key,
  String oldValue,
  String newValue,
  String actor,
  LocalDateTime createdAt
) {
}
