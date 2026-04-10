package com.example.configchangetracker.adapter.inbound.web;

import com.example.configchangetracker.IntegrationTest;
import com.example.configchangetracker.application.service.ConfigurationService;
import com.example.configchangetracker.domain.model.Configuration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@IntegrationTest
class ConfigurationControllerIT {
  @Autowired
  private MockMvc mockMvc;
  @Autowired
  private ConfigurationService configurationService;

  @BeforeEach
  void setUp() {
    configurationService.set(new Configuration()
      .withValue("limit", "100")
      .withValue("mode", "dev")
    );
  }

  @Test
  void shouldReturnConfiguration() throws Exception {
    mockMvc.perform(get("/configuration"))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.values.limit").value("100"))
      .andExpect(jsonPath("$.values.mode").value("dev"));
  }

  @Test
  void shouldReturn404_whenConfigurationNotExists() throws Exception {
    configurationService.set(null);

    mockMvc.perform(get("/configuration"))
      .andExpect(status().isNotFound());
  }
}