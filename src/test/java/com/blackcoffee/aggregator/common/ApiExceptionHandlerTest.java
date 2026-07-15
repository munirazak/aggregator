package com.blackcoffee.aggregator.common;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import java.util.Collections;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class ApiExceptionHandlerTest {

	private final ApiExceptionHandler handler = new ApiExceptionHandler();

	@Test
	void handleValidationError_shouldReturnBadRequestWithMessage() {
		ConstraintViolationException ex = new ConstraintViolationException("validation failed", Collections.<ConstraintViolation<?>>emptySet());

		ResponseEntity<Map<String, String>> response = handler.handleValidationError(ex);

		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
		assertThat(response.getBody()).isNotNull();
		assertThat(response.getBody().get("error")).isEqualTo("validation failed");
	}

	@Test
	void handleIntegrationError_shouldReturnBadGatewayWithMessage() {
		IllegalStateException ex = new IllegalStateException("google places down");

		ResponseEntity<Map<String, String>> response = handler.handleIntegrationError(ex);

		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_GATEWAY);
		assertThat(response.getBody()).isNotNull();
		assertThat(response.getBody().get("error")).isEqualTo("google places down");
	}
}
