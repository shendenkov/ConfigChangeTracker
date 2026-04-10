package com.example.configchangetracker.adapter.inbound.web;

import com.example.configchangetracker.IntegrationTest;
import com.example.configchangetracker.application.dto.ConfigChangeDto;
import com.example.configchangetracker.application.dto.request.ConfigChangeCreateRequest;
import com.example.configchangetracker.application.service.ConfigChangeService;
import com.example.configchangetracker.application.service.ConfigurationService;
import com.example.configchangetracker.application.service.NotificationService;
import com.example.configchangetracker.domain.dao.ConfigChangeDao;
import com.example.configchangetracker.domain.dao.ConfigurationDao;
import com.example.configchangetracker.domain.model.Configuration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@IntegrationTest
class ConfigChangeControllerIT {
  @Autowired
  private MockMvc mockMvc;
  @Autowired
  private ConfigChangeDao configChangeDao;
  @Autowired
  private ConfigurationDao configurationDao;
  @Autowired
  private ConfigChangeService configChangeService;
  @Autowired
  private ConfigurationService configurationService;
  @Autowired
  private NotificationService notificationService;

  @TestConfiguration
  static class MockConfig {
    @Bean
    public NotificationService notificationService() {
      return Mockito.mock(NotificationService.class);
    }
  }

  @BeforeEach
  void setUp() {
    configurationDao.save(new Configuration());
    configChangeDao.deleteAll();
    reset(notificationService);
  }

  @Test
  void shouldCreateConfigChange() throws Exception {
    String requestJson = """
      {
        "key": "limit",
        "value": "100",
        "actor": "test-user"
      }
      """;

    mockMvc.perform(post("/changes")
        .contentType(MediaType.APPLICATION_JSON)
        .content(requestJson))
      .andExpect(status().isCreated())
      .andExpect(header().exists(HttpHeaders.LOCATION))
      .andExpect(jsonPath("$.operation").value("ADD"))
      .andExpect(jsonPath("$.key").value("limit"));

    assertEquals("100", configurationService.get().getValue("limit"));

    verify(notificationService).notifyChange(any());
  }

  @Test
  void shouldReturnBadRequest_whenKeyEmpty() throws Exception {
    String requestJson = """
      {
        "key": "     ",
        "value": "100",
        "actor": "test-user"
      }
      """;

    mockMvc.perform(post("/changes")
        .contentType(MediaType.APPLICATION_JSON)
        .content(requestJson))
      .andExpect(status().isBadRequest())
      .andExpect(jsonPath("$.message").exists());
  }

  @Test
  void shouldReturnBadRequest_whenActorMissing() throws Exception {
    String requestJson = """
      {
        "key": "limit",
        "value": "100"
      }
      """;

    mockMvc.perform(post("/changes")
        .contentType(MediaType.APPLICATION_JSON)
        .content(requestJson))
      .andExpect(status().isBadRequest())
      .andExpect(jsonPath("$.message").exists());
  }

  @Test
  void shouldReturnBadRequest_whenInvalidJson() throws Exception {
    String requestJson = "{qwerty}" ;

    mockMvc.perform(post("/changes")
        .contentType(MediaType.APPLICATION_JSON)
        .content(requestJson))
      .andExpect(status().isBadRequest())
      .andExpect(jsonPath("$.message").exists());
  }

  @Test
  void shouldReturnList() throws Exception {
    mockMvc.perform(get("/changes"))
      .andExpect(status().isOk())
      .andExpect(content().contentType(MediaType.APPLICATION_JSON));
  }

  @Test
  void shouldFilterByType() throws Exception {
    configChangeService.create(
      new ConfigChangeCreateRequest("k1", "v1", "user")
    );
    configChangeService.create(
      new ConfigChangeCreateRequest("k1", "v2", "user")
    );

    mockMvc.perform(get("/changes")
        .param("type", "ADD"))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$[*].operation").value(hasItem("ADD")))
      .andExpect(jsonPath("$.length()").value(1));
  }

  @Test
  void shouldFilterByDateRangeFrom() throws Exception {
    configChangeService.create(
      new ConfigChangeCreateRequest("k1", "v1", "user")
    );
    LocalDate tomorrow = LocalDate.now().plusDays(1);

    mockMvc.perform(get("/changes")
        .param("from", tomorrow.toString()))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.length()").value(0));
  }

  @Test
  void shouldFilterByDateRangeFromAndTo() throws Exception {
    configChangeService.create(
      new ConfigChangeCreateRequest("k1", "v1", "user")
    );
    LocalDate today = LocalDate.now();

    mockMvc.perform(get("/changes")
        .param("from", today.minusDays(1).toString())
        .param("to", today.plusDays(1).toString()))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.length()").value(1));
  }

  @Test
  void shouldFilterByTypeAndDateRange() throws Exception {
    configChangeService.create(
      new ConfigChangeCreateRequest("k1", "v1", "user")
    );
    configChangeService.create(
      new ConfigChangeCreateRequest("k1", "v2", "user")
    );
    LocalDate today = LocalDate.now();

    mockMvc.perform(get("/changes")
        .param("type", "UPDATE")
        .param("from", today.minusDays(1).toString())
        .param("to", today.plusDays(1).toString()))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$[*].operation").value(hasItem("UPDATE")))
      .andExpect(jsonPath("$.length()").value(1));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("invalidFilterCases")
  void shouldReturn400ForInvalidParams(String testName, String type, String from, String to) throws Exception {
    var request = get("/changes");

    if (type != null) request.param("type", type);
    if (from != null) request.param("from", from);
    if (to != null) request.param("to", to);

    mockMvc.perform(request)
      .andExpect(status().isBadRequest())
      .andExpect(jsonPath("$.message").exists());
  }

  private static Stream<Arguments> invalidFilterCases() {
    return Stream.of(
      Arguments.of("Filter wrong type", "WRONG", null, null),
      Arguments.of("Filter empty type", "", null, null),
      Arguments.of("Filter invalid parameter format", null, "null", null),
      Arguments.of("Filter invalid date format", null, "2024/01/01", null),
      Arguments.of("Filter from > to", null, "2024-01-10", "2024-01-01")
    );
  }

  @Test
  void shouldReturnDetails() throws Exception {
    ConfigChangeDto created = configChangeService.create(
      new ConfigChangeCreateRequest("limit", "200", "test-user")
    );

    mockMvc.perform(get("/changes/{id}", created.id()))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.id").value(created.id()))
      .andExpect(jsonPath("$.operation").value("ADD"))
      .andExpect(jsonPath("$.key").value("limit"))
      .andExpect(jsonPath("$.oldValue").value(nullValue()))
      .andExpect(jsonPath("$.newValue").value("200"))
      .andExpect(jsonPath("$.actor").value("test-user"));
  }

  @Test
  void shouldReturn404_whenNotFound() throws Exception {
    mockMvc.perform(get("/changes/{id}", 99999))
      .andExpect(status().isNotFound());
  }
}