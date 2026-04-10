package com.example.configchangetracker.application.service;

import com.example.configchangetracker.domain.model.ConfigChange;
import io.github.resilience4j.retry.annotation.Retry;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
@RequiredArgsConstructor
public class NotificationServiceBase implements NotificationService {
  private final WebClient.Builder webClientBuilder;
  @Value("${app.notification-server.protocol}")
  private String serverProtocol;
  @Value("${app.notification-server.host}")
  private String serverHost;
  @Value("${app.notification-server.port}")
  private int serverPort;
  @Value("${app.notification-server.path}")
  private String serverPath;
  private WebClient webClient;

  @PostConstruct
  public void init() {
    this.webClient = webClientBuilder
      .baseUrl(serverProtocol + "://" + serverHost + (serverPort > 0 ? ":" + serverPort : ""))
      .build();
  }

  @Override
  public void setNotificationServerPort(int port) {
    this.webClient = webClientBuilder
      .baseUrl(serverProtocol + "://" + serverHost + (port > 0 ? ":" + port : ""))
      .build();
  }

  @Retry(name = "notificationRetry", fallbackMethod = "fallbackNotification")
  @Override
  public void notifyChange(ConfigChange configChange) {
    webClient.post()
      .uri(serverPath)
      .bodyValue(configChange)
      .retrieve()
      .bodyToMono(String.class)
      .doOnNext(System.out::println)
      .block();
  }

  public void fallbackNotification(ConfigChange configChange, Throwable t) {
    System.out.println("Notification about config change #" + configChange.getId() + " failed: " + t.getMessage());
  }
}
