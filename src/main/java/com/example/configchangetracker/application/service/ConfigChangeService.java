package com.example.configchangetracker.application.service;

import com.example.configchangetracker.application.dto.ConfigChangeDto;
import com.example.configchangetracker.application.dto.ConfigChangeFilter;
import com.example.configchangetracker.application.dto.request.ConfigChangeCreateRequest;
import com.example.configchangetracker.application.dto.response.ConfigChangeGetDetailsResponse;

import java.util.List;

public interface ConfigChangeService {
  ConfigChangeDto create(ConfigChangeCreateRequest request);

  List<ConfigChangeDto> getList(ConfigChangeFilter filter);

  ConfigChangeGetDetailsResponse getDetails(Long id);
}
