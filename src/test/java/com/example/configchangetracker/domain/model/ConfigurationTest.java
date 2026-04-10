package com.example.configchangetracker.domain.model;

import com.example.configchangetracker.UnitTest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@UnitTest
class ConfigurationTest {
  @Test
  void shouldCreateEmptyConfiguration() {
    // given+when
    Configuration config = new Configuration();

    // then
    assertTrue(config.getAllValues().isEmpty());
    assertNull(config.getValue("any"));
  }

  @Test
  void shouldAddValue() {
    // given
    Configuration config = new Configuration();

    // when
    Configuration updated = config.withValue("key", "value");

    // then
    assertEquals("value", updated.getValue("key"));
    assertTrue(config.getAllValues().isEmpty());
  }

  @Test
  void shouldUpdateValue() {
    // given+when
    Configuration config = new Configuration()
      .withValue("key", "value1")
      .withValue("key", "value2");

    // then
    assertEquals("value2", config.getValue("key"));
  }

  @Test
  void shouldDeleteValue_whenNullProvided() {
    // given+when
    Configuration config = new Configuration()
      .withValue("key", "value")
      .withValue("key", null);

    // then
    assertNull(config.getValue("key"));
  }

  @Test
  void shouldBeImmutable() {
    // given+when
    Configuration config = new Configuration();
    Configuration updated = config.withValue("key", "value");

    // then
    assertTrue(config.getAllValues().isEmpty());
    assertEquals("value", updated.getValue("key"));
  }
}