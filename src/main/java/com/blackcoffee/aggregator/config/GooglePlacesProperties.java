package com.blackcoffee.aggregator.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "external.google-places")
public record GooglePlacesProperties(
		@NotBlank String baseUrl,
		String apiKey,
		@NotBlank String fieldMask,
		int connectTimeoutMs,
		int readTimeoutMs,
		int maxRetries,
		long retryBackoffMs,
		int circuitFailureThreshold,
		long circuitOpenMs
) {
	public boolean hasApiKey() {
		return apiKey != null && !apiKey.isBlank();
	}
}
