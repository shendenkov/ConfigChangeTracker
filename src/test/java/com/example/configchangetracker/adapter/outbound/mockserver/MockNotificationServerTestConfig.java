package com.example.configchangetracker.adapter.outbound.mockserver;

import com.example.configchangetracker.application.service.NotificationService;
import jakarta.annotation.PreDestroy;
import okhttp3.mockwebserver.Dispatcher;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpStatus;

import java.io.IOException;

@TestConfiguration
public class MockNotificationServerTestConfig {
  private MockWebServer mockWebServer;

  @Bean
  public MockWebServer mockWebServer(NotificationService notificationService) throws IOException {
    mockWebServer = new MockWebServer();
    mockWebServer.start(0);

    mockWebServer.enqueue(
      new MockResponse()
        .setResponseCode(HttpStatus.OK.value())
        .setBody("Notification received")
    );
    mockWebServer.setDispatcher(new Dispatcher() {
      @Override
      public @NonNull MockResponse dispatch(@NonNull RecordedRequest request) {
        if ("/notify".equals(request.getPath()) && "POST".equals(request.getMethod())) {
          return new MockResponse()
            .setResponseCode(HttpStatus.OK.value())
            .setBody("Notification received");
        }
        return new MockResponse()
          .setResponseCode(HttpStatus.NOT_FOUND.value());
      }
    });

    notificationService.setNotificationServerPort(mockWebServer.getPort());

    return mockWebServer;
  }

  @PreDestroy
  public void stopServer() throws IOException {
    if (mockWebServer != null) {
      mockWebServer.shutdown();
    }
  }
}