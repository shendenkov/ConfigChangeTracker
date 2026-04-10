package com.example.configchangetracker.application.dto;

import com.example.configchangetracker.UnitTest;
import com.example.configchangetracker.domain.model.ChangeType;
import com.example.configchangetracker.domain.model.ConfigChange;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

@UnitTest
class ConfigChangeDtoTest {
  @Test
  void shouldMapDomainToDto() {
    // given
    ConfigChange change = createConfigChange(ChangeType.ADD);
    change.setKey("testKey");
    change.setCreatedAt(LocalDateTime.of(2024, 1, 10, 12, 30));

    // when
    ConfigChangeDto dto = ConfigChangeDto.fromDomainModel(change);

    // then
    assertEquals(1L, dto.id());
    assertEquals("ADD", dto.operation());
    assertEquals("testKey", dto.key());
    assertEquals(LocalDate.of(2024, 1, 10), dto.createdAt());
  }

  @Test
  void shouldMapOperationAsString() {
    // given
    ConfigChange change = createConfigChange(ChangeType.DELETE);

    // when
    ConfigChangeDto dto = ConfigChangeDto.fromDomainModel(change);

    // then
    assertEquals("DELETE", dto.operation());
  }

  @Test
  void shouldConvertDateTimeToDateOnly() {
    // given
    LocalDateTime now = LocalDateTime.of(2025, 5, 20, 18, 45);
    ConfigChange change = createConfigChange(ChangeType.UPDATE);
    change.setCreatedAt(now);

    // when
    ConfigChangeDto dto = ConfigChangeDto.fromDomainModel(change);

    // then
    assertEquals(LocalDate.of(2025, 5, 20), dto.createdAt());
  }

  private ConfigChange createConfigChange(ChangeType type) {
    ConfigChange change = new ConfigChange();
    change.setId(1L);
    change.setOperation(type);
    change.setKey("key");
    change.setCreatedAt(LocalDateTime.now());
    return change;
  }
}