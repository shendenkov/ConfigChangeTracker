package com.example.configchangetracker.application.dto.response;

import java.util.Map;

public record ConfigurationGetDetailsResponse(
  Map<String, String> values
) {
}
