package com.example.configchangetracker.application.service;

import com.example.configchangetracker.UnitTest;
import com.example.configchangetracker.application.dto.response.ConfigurationGetDetailsResponse;
import com.example.configchangetracker.application.exception.NotFoundException;
import com.example.configchangetracker.domain.dao.ConfigurationDao;
import com.example.configchangetracker.domain.model.Configuration;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@UnitTest
class ConfigurationServiceBaseTest {
  @Mock
  private ConfigurationDao configurationDao;
  @InjectMocks
  private ConfigurationServiceBase service;

  @Test
  void shouldReturnConfigurationDetails() {
    // given
    Configuration configuration = new Configuration();
    configuration = configuration.withValue("key", "value");

    when(configurationDao.get())
      .thenReturn(Optional.of(configuration));

    // when
    ConfigurationGetDetailsResponse result = service.getConfigurationDetails();

    // then
    assertNotNull(result);
    assertEquals("value", result.values().get("key"));

    verify(configurationDao).get();
  }

  @Test
  void shouldThrowNotFound_whenGetConfigurationDetailsAndEmpty() {
    // given
    when(configurationDao.get())
      .thenReturn(Optional.empty());

    // when + then
    NotFoundException ex = assertThrows(NotFoundException.class, () -> service.getConfigurationDetails());

    assertEquals("Configuration not found", ex.getMessage());
  }

  @Test
  void shouldReturnConfiguration_whenGet() {
    // given
    Configuration configuration = new Configuration();

    when(configurationDao.get())
      .thenReturn(Optional.of(configuration));

    // when
    Configuration result = service.get();

    // then
    assertNotNull(result);
    verify(configurationDao).get();
  }

  @Test
  void shouldThrowNotFound_whenGetAndEmpty() {
    // given
    when(configurationDao.get())
      .thenReturn(Optional.empty());

    // when + then
    assertThrows(NotFoundException.class, () -> service.get());
  }

  @Test
  void shouldSetConfiguration() {
    // given
    Configuration configuration = new Configuration();

    // when
    service.set(configuration);

    // then
    verify(configurationDao).save(configuration);
  }
}