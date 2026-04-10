package com.example.configchangetracker.adapter.outbound.mockserver;

import jakarta.annotation.PreDestroy;
import okhttp3.mockwebserver.Dispatcher;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;

import java.io.IOException;

@Configuration
@Profile({"dev"})
public class MockNotificationServerConfig {
  @Value("${app.notification-server.port}")
  private int mockServerPort;
  @Value("${app.notification-server.path}")
  private String mockServerPath;
  private MockWebServer mockWebServer;

  @Bean
  public MockWebServer mockNotificationServer() throws IOException {
    mockWebServer = new MockWebServer();
    mockWebServer.start(mockServerPort);

    mockWebServer.setDispatcher(new Dispatcher() {
      @Override
      public @NonNull MockResponse dispatch(@NonNull RecordedRequest request) {
        if (HttpMethod.POST.name().equals(request.getMethod()) && mockServerPath.equals(request.getPath())) {
          System.out.println("Mock Notification Server: Received " + request.getBody().readUtf8());
          return new MockResponse()
            .setResponseCode(HttpStatus.OK.value())
            .setBody("Notification sent");
        }
        return new MockResponse()
          .setResponseCode(HttpStatus.NOT_FOUND.value());
      }
    });

    return mockWebServer;
  }

  @PreDestroy
  public void stopServer() throws IOException {
    if (mockWebServer != null) {
      mockWebServer.shutdown();
    }
  }
}
