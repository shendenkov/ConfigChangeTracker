package com.example.configchangetracker.application.service;

import com.example.configchangetracker.UnitTest;
import com.example.configchangetracker.application.dto.ConfigChangeDto;
import com.example.configchangetracker.application.dto.ConfigChangeFilter;
import com.example.configchangetracker.application.dto.request.ConfigChangeCreateRequest;
import com.example.configchangetracker.application.dto.response.ConfigChangeGetDetailsResponse;
import com.example.configchangetracker.application.exception.NotFoundException;
import com.example.configchangetracker.domain.dao.ConfigChangeDao;
import com.example.configchangetracker.domain.model.ChangeType;
import com.example.configchangetracker.domain.model.ConfigChange;
import com.example.configchangetracker.domain.model.Configuration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@UnitTest
class ConfigChangeServiceBaseTest {
  @Mock
  private ConfigChangeDao configChangeDao;
  @Mock
  private ConfigurationService configurationService;
  @Mock
  private NotificationService notificationService;
  @InjectMocks
  private ConfigChangeServiceBase service;

  @ParameterizedTest(name = "{0}")
  @MethodSource("provideChangeCases")
  void shouldCreateChange(String testName, String oldValue, String newValue, ChangeType expectedType) {
    // given
    Configuration configuration = new Configuration();
    configuration = configuration.withValue("limit", oldValue);
    ConfigChange saved = createConfigChange(1L, expectedType);
    ConfigChangeCreateRequest request = new ConfigChangeCreateRequest("limit", newValue, "user1");

    ArgumentCaptor<ConfigChange> captor = ArgumentCaptor.forClass(ConfigChange.class);
    when(configurationService.get())
      .thenReturn(configuration);
    when(configChangeDao.save(any()))
      .thenReturn(saved);

    // when
    ConfigChangeDto result = service.create(request);

    // then
    assertNotNull(result);
    assertEquals(1L, result.id());

    verify(configurationService).set(any());
    verify(configChangeDao).save(captor.capture());
    verify(notificationService).notifyChange(any());

    ConfigChange change = captor.getValue();
    assertEquals(expectedType, change.getOperation());
  }

  private static Stream<Arguments> provideChangeCases() {
    return Stream.of(
      Arguments.of("ADD case", null, "value", ChangeType.ADD),
      Arguments.of("UPDATE case", "old", "new", ChangeType.UPDATE),
      Arguments.of("DELETE case", "old", null, ChangeType.DELETE)
    );
  }

  @Test
  void shouldReturnList() {
    // given
    ConfigChangeFilter filter = new ConfigChangeFilter();
    ConfigChange change1 = createConfigChange(1L, ChangeType.ADD);
    ConfigChange change2 = createConfigChange(2L, ChangeType.UPDATE);
    ConfigChange change3 = createConfigChange(3L, ChangeType.DELETE);

    when(configChangeDao.findByFilter(filter))
      .thenReturn(List.of(change1, change2, change3));

    // when
    List<ConfigChangeDto> result = service.getList(filter);

    // then
    assertEquals(3, result.size());
    assertEquals(1L, result.get(0).id());
    assertEquals(2L, result.get(1).id());
    assertEquals(3L, result.get(2).id());

    verify(configChangeDao).findByFilter(filter);
  }

  @Test
  void shouldReturnEmptyList() {
    // given
    ConfigChangeFilter filter = new ConfigChangeFilter();

    when(configChangeDao.findByFilter(filter))
      .thenReturn(List.of());

    // when
    List<ConfigChangeDto> result = service.getList(filter);

    // then
    assertTrue(result.isEmpty());
  }

  @Test
  void shouldHandleNullFilter() {
    // given
    when(configChangeDao.findByFilter(null))
      .thenReturn(List.of());

    // when
    List<ConfigChangeDto> result = service.getList(null);

    // then
    assertNotNull(result);
  }

  @ParameterizedTest(name = "from={0}, to={1}, shouldThrow={2}")
  @MethodSource("filterValidationCases")
  void shouldValidateFilterDates(LocalDateTime from, LocalDateTime to, boolean shouldThrow) {
    // given
    ConfigChangeFilter filter = new ConfigChangeFilter(null, from, to);

    // when+then
    if (shouldThrow) {
      assertThrows(IllegalArgumentException.class, () -> service.getList(filter));
    } else {
      assertDoesNotThrow(() -> service.getList(filter));
    }
  }

  private static Stream<Arguments> filterValidationCases() {
    LocalDateTime d1 = LocalDateTime.of(2024, 1, 1, 0, 0);
    LocalDateTime d2 = LocalDateTime.of(2024, 1, 10, 0, 0);
    return Stream.of(
      Arguments.of(d1, d2, false),
      Arguments.of(d1, d1, false),
      Arguments.of(d2, d1, true),
      Arguments.of(null, d1, false),
      Arguments.of(d1, null, false),
      Arguments.of(null, null, false)
    );
  }

  @Test
  void shouldReturnDetails_whenChangeExists() {
    // given
    Long id = 1L;
    ConfigChange change = createConfigChange(id, ChangeType.UPDATE);
    change.setKey("limit");
    change.setOldValue("100");
    change.setNewValue("200");
    change.setActor("user");

    when(configChangeDao.findById(id))
      .thenReturn(Optional.of(change));

    // when
    ConfigChangeGetDetailsResponse result = service.getDetails(id);

    // then
    assertNotNull(result);
    assertEquals(id, result.id());
    assertEquals("UPDATE", result.operation());
    assertEquals("limit", result.key());
    assertEquals("100", result.oldValue());
    assertEquals("200", result.newValue());
    assertEquals("user", result.actor());

    verify(configChangeDao).findById(id);
  }

  @Test
  void shouldThrowNotFound_whenChangeDoesNotExist() {
    // given
    Long id = 1L;

    when(configChangeDao.findById(id))
      .thenReturn(Optional.empty());

    // when + then
    NotFoundException ex = assertThrows(NotFoundException.class, () -> service.getDetails(id));

    assertEquals("Config change not found", ex.getMessage());

    verify(configChangeDao).findById(id);
  }

  private ConfigChange createConfigChange(Long id, ChangeType type) {
    ConfigChange configChange = new ConfigChange();
    configChange.setId(id);
    configChange.setOperation(type);
    configChange.setCreatedAt(LocalDateTime.now());
    return configChange;
  }
}