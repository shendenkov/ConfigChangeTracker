package com.example.configchangetracker.adapter.inbound.web;

import com.example.configchangetracker.adapter.inbound.web.error.ErrorResponse;
import com.example.configchangetracker.application.dto.response.ConfigurationGetDetailsResponse;
import com.example.configchangetracker.application.service.ConfigurationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/configuration")
@RequiredArgsConstructor
public class ConfigurationController {
  private final ConfigurationService configurationService;

  @GetMapping
  @Operation(
    summary = "Get configuration",
    description = "Retrieve a current configuration details. Idempotent."
  )
  @ApiResponses(value = {
    @ApiResponse(responseCode = "200", description = "Processed successfully",
      content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ConfigurationGetDetailsResponse.class))}),
    @ApiResponse(responseCode = "404", description = "Not found",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  })
  public ResponseEntity<ConfigurationGetDetailsResponse> getConfiguration() {
    ConfigurationGetDetailsResponse detailsResponse = configurationService.getConfigurationDetails();
    return ResponseEntity.ok(detailsResponse);
  }
}
