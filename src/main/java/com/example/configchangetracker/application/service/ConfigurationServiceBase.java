package com.example.configchangetracker.application.service;

import com.example.configchangetracker.application.dto.response.ConfigurationGetDetailsResponse;
import com.example.configchangetracker.application.exception.NotFoundException;
import com.example.configchangetracker.domain.dao.ConfigurationDao;
import com.example.configchangetracker.domain.model.Configuration;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ConfigurationServiceBase implements ConfigurationService {
  private final ConfigurationDao configurationDao;

  @Override
  public ConfigurationGetDetailsResponse getConfigurationDetails() {
    Configuration configuration = configurationDao.get()
      .orElseThrow(() -> new NotFoundException("Configuration not found"));
    return new ConfigurationGetDetailsResponse(configuration.getAllValues());
  }

  @Override
  public Configuration get() {
    return configurationDao.get()
      .orElseThrow(() -> new NotFoundException("Configuration not found"));
  }

  @Override
  public void set(Configuration configuration) {
    configurationDao.save(configuration);
  }
}
