package com.example.configchangetracker.application.dto.request;

import jakarta.validation.constraints.NotBlank;

public record ConfigChangeCreateRequest(
  @NotBlank(message = "Key can not be empty")
  String key,
  String value,
  @NotBlank(message = "Actor can not be empty")
  String actor
) {
}
