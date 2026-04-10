package com.example.configchangetracker.application.service;

import com.example.configchangetracker.domain.model.ConfigChange;

public interface NotificationService {
  void setNotificationServerPort(int port);

  void notifyChange(ConfigChange configChange);
}
