package com.example.configchangetracker.application.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record ConfigChangeFilter(
  String type,
  LocalDateTime from,
  LocalDateTime to
) {
  public ConfigChangeFilter() {
    this(null, (LocalDateTime) null, null);
  }

  public ConfigChangeFilter(String type, LocalDate from, LocalDate to) {
    this(type, from == null ? null : from.atStartOfDay(), to == null ? null : to.atTime(LocalTime.MAX));
  }
}
