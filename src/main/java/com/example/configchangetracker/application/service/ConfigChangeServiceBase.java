package com.example.configchangetracker.application.service;

import com.example.configchangetracker.application.dto.ConfigChangeDto;
import com.example.configchangetracker.application.dto.ConfigChangeFilter;
import com.example.configchangetracker.application.dto.request.ConfigChangeCreateRequest;
import com.example.configchangetracker.application.dto.response.ConfigChangeGetDetailsResponse;
import com.example.configchangetracker.application.exception.NotFoundException;
import com.example.configchangetracker.domain.dao.ConfigChangeDao;
import com.example.configchangetracker.domain.model.ChangeType;
import com.example.configchangetracker.domain.model.ConfigChange;
import com.example.configchangetracker.domain.model.Configuration;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ConfigChangeServiceBase implements ConfigChangeService {
  private final ConfigChangeDao configChangeDao;
  private final ConfigurationService configurationService;
  private final NotificationService notificationService;

  @Override
  public ConfigChangeDto create(ConfigChangeCreateRequest request) {
    Configuration configuration = configurationService.get();
    String oldValue = configuration.getValue(request.key());

    configuration = configuration.withValue(request.key(), request.value());

    ChangeType operation = getChangeType(request.value(), oldValue);

    ConfigChange change = new ConfigChange();
    change.setOperation(operation);
    change.setKey(request.key());
    change.setOldValue(oldValue);
    change.setNewValue(request.value());
    change.setActor(request.actor());

    change.validate();

    configurationService.set(configuration);
    ConfigChange saved = configChangeDao.save(change);

    notificationService.notifyChange(change);

    return ConfigChangeDto.fromDomainModel(saved);
  }

  private ChangeType getChangeType(String newValue, String oldValue) {
    ChangeType operation;
    if (oldValue == null) {
      operation = ChangeType.ADD;
    } else if (newValue == null) {
      operation = ChangeType.DELETE;
    } else {
      operation = ChangeType.UPDATE;
    }
    return operation;
  }

  @Override
  public List<ConfigChangeDto> getList(ConfigChangeFilter filter) {
    if (filter != null
      && filter.from() != null
      && filter.to() != null
      && filter.from().isAfter(filter.to())) {
      throw new IllegalArgumentException("Wrong filter: from must be before to");
    }
    return configChangeDao.findByFilter(filter).stream()
      .map(ConfigChangeDto::fromDomainModel)
      .toList();
  }

  @Override
  public ConfigChangeGetDetailsResponse getDetails(Long id) {
    ConfigChange change = configChangeDao.findById(id)
      .orElseThrow(() -> new NotFoundException("Config change not found"));

    return new ConfigChangeGetDetailsResponse(
      change.getId(),
      change.getOperation().name(),
      change.getKey(),
      change.getOldValue(),
      change.getNewValue(),
      change.getActor(),
      change.getCreatedAt()
    );
  }
}
