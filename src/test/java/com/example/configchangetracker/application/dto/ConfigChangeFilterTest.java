package com.example.configchangetracker.application.dto;

import com.example.configchangetracker.UnitTest;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

@UnitTest
class ConfigChangeFilterTest {
  @Test
  void shouldCreateEmptyFilter() {
    // given+when
    ConfigChangeFilter filter = new ConfigChangeFilter();

    // then
    assertNull(filter.type());
    assertNull(filter.from());
    assertNull(filter.to());
  }

  @Test
  void shouldConvertLocalDateToDateTimeRange() {
    // given
    LocalDate from = LocalDate.of(2024, 1, 10);
    LocalDate to = LocalDate.of(2024, 1, 20);

    // when
    ConfigChangeFilter filter = new ConfigChangeFilter("ADD", from, to);

    // then
    assertEquals("ADD", filter.type());
    assertEquals(LocalDateTime.of(2024, 1, 10, 0, 0), filter.from());
    assertEquals(to.atTime(LocalTime.MAX), filter.to());
  }

  @Test
  void shouldHandleNullDates() {
    // given+when
    ConfigChangeFilter filter = new ConfigChangeFilter("UPDATE", (LocalDate) null, null);

    // then
    assertEquals("UPDATE", filter.type());
    assertNull(filter.from());
    assertNull(filter.to());
  }

  @Test
  void shouldHandleOnlyFromDate() {
    // given
    LocalDate from = LocalDate.of(2024, 1, 10);

    // when
    ConfigChangeFilter filter = new ConfigChangeFilter("DELETE", from, null);

    // then
    assertEquals(LocalDateTime.of(2024, 1, 10, 0, 0), filter.from());
    assertNull(filter.to());
  }

  @Test
  void shouldHandleOnlyToDate() {
    // given
    LocalDate to = LocalDate.of(2024, 1, 20);

    // when
    ConfigChangeFilter filter = new ConfigChangeFilter("ADD", null, to);

    // then
    assertNull(filter.from());
    assertEquals(to.atTime(LocalTime.MAX), filter.to());
  }
}