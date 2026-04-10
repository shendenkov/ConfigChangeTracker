package com.example.configchangetracker.application.service;

import com.example.configchangetracker.application.dto.response.ConfigurationGetDetailsResponse;
import com.example.configchangetracker.domain.model.Configuration;

public interface ConfigurationService {
  ConfigurationGetDetailsResponse getConfigurationDetails();

  Configuration get();

  void set(Configuration configuration);
}
