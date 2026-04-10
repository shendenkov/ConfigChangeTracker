package com.example.configchangetracker.application.service;

import com.example.configchangetracker.UnitTest;
import com.example.configchangetracker.domain.model.ChangeType;
import com.example.configchangetracker.domain.model.ConfigChange;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@UnitTest
class NotificationServiceBaseTest {
  @Mock
  private WebClient.Builder webClientBuilder;
  @Mock
  private WebClient webClient;
  @Mock
  private WebClient.RequestBodyUriSpec requestBodyUriSpec;
  @Mock
  private WebClient.RequestBodySpec requestBodySpec;
  @Mock
  private WebClient.RequestHeadersSpec<?> requestHeadersSpec;
  @Mock
  private WebClient.ResponseSpec responseSpec;
  private NotificationServiceBase service;

  @BeforeEach
  void setUp() {
    when(webClientBuilder.baseUrl(anyString()))
      .thenReturn(webClientBuilder);
    when(webClientBuilder.build())
      .thenReturn(webClient);

    service = new NotificationServiceBase(webClientBuilder);

    ReflectionTestUtils.setField(service, "serverProtocol", "http");
    ReflectionTestUtils.setField(service, "serverHost", "localhost");
    ReflectionTestUtils.setField(service, "serverPort", 8080);
    ReflectionTestUtils.setField(service, "serverPath", "/notify");

    service.init();
  }

  @Test
  void shouldSendNotification() {
    // given
    ArgumentCaptor<ConfigChange> captor = ArgumentCaptor.forClass(ConfigChange.class);
    ConfigChange change = new ConfigChange();
    change.setId(1L);
    change.setOperation(ChangeType.UPDATE);
    change.setKey("key");
    change.setOldValue("oldValue");
    change.setNewValue("newValue");
    change.setActor("actor");
    change.setCreatedAt(LocalDateTime.now());

    when(webClient.post())
      .thenReturn(requestBodyUriSpec);
    when(requestBodyUriSpec.uri("/notify"))
      .thenReturn(requestBodySpec);
    doReturn(requestHeadersSpec)
      .when(requestBodySpec)
      .bodyValue(any());
    when(requestHeadersSpec.retrieve())
      .thenReturn(responseSpec);
    when(responseSpec.bodyToMono(String.class))
      .thenReturn(Mono.just("ok"));

    // when
    service.notifyChange(change);

    // then
    verify(webClient).post();
    verify(requestBodyUriSpec).uri("/notify");
    verify(requestBodySpec).bodyValue(captor.capture());

    assertEquals(change, captor.getValue());
  }
}