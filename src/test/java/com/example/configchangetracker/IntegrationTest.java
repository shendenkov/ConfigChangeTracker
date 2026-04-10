package com.example.configchangetracker;

import com.example.configchangetracker.adapter.outbound.mockserver.MockNotificationServerTestConfig;
import org.junit.jupiter.api.Tag;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest
@Tag("integration")
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(MockNotificationServerTestConfig.class)
public @interface IntegrationTest {
}
