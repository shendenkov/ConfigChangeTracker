package com.example.configchangetracker.domain.model;

import java.util.HashMap;
import java.util.Map;

public class Configuration {
  private final Map<String, String> values;

  public Configuration() {
    this.values = Map.of();
  }

  private Configuration(Map<String, String> values) {
    this.values = Map.copyOf(values);
  }

  public Map<String, String> getAllValues() {
    return values;
  }

  public String getValue(String key) {
    return values.get(key);
  }

  public Configuration withValue(String key, String value) {
    Map<String, String> newMap = new HashMap<>(values);
    if (value == null) {
      newMap.remove(key);
    } else {
      newMap.put(key, value);
    }
    return new Configuration(newMap);
  }
}
