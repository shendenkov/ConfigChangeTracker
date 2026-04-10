package com.example.configchangetracker.adapter.outbound.persistence.inmemory;

import com.example.configchangetracker.application.dto.ConfigChangeFilter;
import com.example.configchangetracker.domain.dao.ConfigChangeDao;
import com.example.configchangetracker.domain.model.ChangeType;
import com.example.configchangetracker.domain.model.ConfigChange;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Repository
@Profile({"dev", "test"})
public class ConfigChangeDaoInMemory implements ConfigChangeDao {
  private final Map<Long, ConfigChange> storage = new ConcurrentHashMap<>();
  private final AtomicLong counter = new AtomicLong(1);

  @Override
  public void deleteAll() {
    storage.clear();
  }

  @Override
  public ConfigChange save(ConfigChange change) {
    if (change.getId() == null) {
      change.setId(counter.getAndIncrement());
      change.setCreatedAt(LocalDateTime.now());
    }
    storage.put(change.getId(), change);
    return change;
  }

  @Override
  public Optional<ConfigChange> findById(Long id) {
    return Optional.ofNullable(storage.get(id));
  }

  /**
   * Type (optional)
   * DateTimes inclusive (optional)
   */
  @Override
  public List<ConfigChange> findByFilter(ConfigChangeFilter filter) {
    return storage.values().stream()
      .filter(c -> filter.type() == null || c.getOperation() == ChangeType.valueOf(filter.type()))
      .filter(c -> filter.from() == null || !c.getCreatedAt().isBefore(filter.from()))
      .filter(c -> filter.to() == null || !c.getCreatedAt().isAfter(filter.to()))
      .collect(Collectors.toList());
  }
}
