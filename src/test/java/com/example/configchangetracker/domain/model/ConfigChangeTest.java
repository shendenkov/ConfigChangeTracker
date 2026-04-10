package com.example.configchangetracker.domain.model;

import com.example.configchangetracker.UnitTest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@UnitTest
class ConfigChangeTest {
  @Test
  void shouldPassValidation_whenAllFieldsAreValid() {
    // given
    ConfigChange change = createConfigChange();

    // when+then
    assertDoesNotThrow(change::validate);
  }

  @Test
  void shouldThrow_whenOperationIsNull() {
    // given
    ConfigChange change = createConfigChange();
    change.setOperation(null);

    // when+then
    IllegalStateException ex = assertThrows(IllegalStateException.class, change::validate);
    assertEquals("Operation is required", ex.getMessage());
  }

  @Test
  void shouldThrow_whenKeyIsNull() {
    // given
    ConfigChange change = createConfigChange();
    change.setKey(null);

    // when+then
    IllegalStateException ex = assertThrows(IllegalStateException.class, change::validate);
    assertEquals("Key is required", ex.getMessage());
  }

  @Test
  void shouldThrow_whenKeyIsBlank() {
    // given
    ConfigChange change = createConfigChange();
    change.setKey("   ");

    // when+then
    IllegalStateException ex = assertThrows(IllegalStateException.class, change::validate);
    assertEquals("Key is required", ex.getMessage());
  }

  @Test
  void shouldThrow_whenActorIsNull() {
    // given
    ConfigChange change = createConfigChange();
    change.setActor(null);

    // when+then
    IllegalStateException ex = assertThrows(IllegalStateException.class, change::validate);
    assertEquals("Actor is required", ex.getMessage());
  }

  @Test
  void shouldThrow_whenActorIsBlank() {
    // given
    ConfigChange change = createConfigChange();
    change.setActor("   ");

    // when+then
    IllegalStateException ex = assertThrows(IllegalStateException.class, change::validate);
    assertEquals("Actor is required", ex.getMessage());
  }

  private ConfigChange createConfigChange() {
    ConfigChange change = new ConfigChange();
    change.setOperation(ChangeType.ADD);
    change.setKey("key");
    change.setActor("system");
    return change;
  }
}