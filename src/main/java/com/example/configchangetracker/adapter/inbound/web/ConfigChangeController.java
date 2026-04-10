package com.example.configchangetracker.adapter.inbound.web;

import com.example.configchangetracker.adapter.inbound.web.error.ErrorResponse;
import com.example.configchangetracker.application.dto.ConfigChangeDto;
import com.example.configchangetracker.application.dto.ConfigChangeFilter;
import com.example.configchangetracker.application.dto.request.ConfigChangeCreateRequest;
import com.example.configchangetracker.application.dto.response.ConfigChangeGetDetailsResponse;
import com.example.configchangetracker.application.service.ConfigChangeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.time.LocalDate;
import java.util.List;

@Validated
@RestController
@RequestMapping("/changes")
@RequiredArgsConstructor
public class ConfigChangeController {
  private final ConfigChangeService configChangeService;

  @PostMapping
  @Operation(
    summary = "Create config change",
    description = "Creates a new config change to domain-specific rules."
  )
  @ApiResponses(value = {
    @ApiResponse(responseCode = "201", description = "Processed successfully",
      content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ConfigChangeDto.class))}),
    @ApiResponse(responseCode = "400", description = "Create failed",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  })
  public ResponseEntity<ConfigChangeDto> createConfigChange(@Valid @RequestBody ConfigChangeCreateRequest request) {
    ConfigChangeDto created = configChangeService.create(request);
    String location = ServletUriComponentsBuilder.fromCurrentRequest()
      .path("/{id}")
      .buildAndExpand(created.id())
      .toUriString();
    return ResponseEntity
      .status(HttpStatus.CREATED)
      .header(HttpHeaders.LOCATION, location)
      .body(created);
  }

  @GetMapping
  @Operation(
    summary = "List config changes",
    description = "Retrieve a list of config changes to domain-specific rules filtered by type and date range. Idempotent."
  )
  @ApiResponses(value = {
    @ApiResponse(responseCode = "200", description = "List of config changes",
      content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ConfigChangeDto.class))}),
    @ApiResponse(responseCode = "400", description = "Invalid request",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  })
  public ResponseEntity<List<ConfigChangeDto>> getList(
    @RequestParam(required = false)
    @Pattern(regexp = "ADD|UPDATE|DELETE", message = "Invalid type") String type,
    @RequestParam(required = false)
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
    @RequestParam(required = false)
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
  ) {
    ConfigChangeFilter filter = new ConfigChangeFilter(type, from, to);
    List<ConfigChangeDto> listResponse = configChangeService.getList(filter);
    return ResponseEntity.ok(listResponse);
  }

  @GetMapping("/{id}")
  @Operation(
    summary = "Get config change details",
    description = "Retrieve a config change to domain-specific rules details by id. Idempotent."
  )
  @ApiResponses(value = {
    @ApiResponse(responseCode = "200", description = "Processed successfully",
      content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ConfigChangeGetDetailsResponse.class))}),
    @ApiResponse(responseCode = "404", description = "Not found",
      content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  })
  public ResponseEntity<ConfigChangeGetDetailsResponse> getDetails(@PathVariable("id") long id) {
    ConfigChangeGetDetailsResponse detailsResponse = configChangeService.getDetails(id);
    return ResponseEntity.ok(detailsResponse);
  }
}
