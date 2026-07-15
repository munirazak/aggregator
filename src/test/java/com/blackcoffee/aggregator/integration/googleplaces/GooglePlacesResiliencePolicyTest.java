package com.blackcoffee.aggregator.integration.googleplaces;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThat;

import com.blackcoffee.aggregator.config.GooglePlacesProperties;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.ResourceAccessException;

class GooglePlacesResiliencePolicyTest {

	private final GooglePlacesProperties properties = new GooglePlacesProperties(
			"https://places.googleapis.com",
			"key",
			"places.id",
			1000,
			1000,
			2,
			1,
			2,
			50
	);

	@Test
	void shouldRetry_respectsMaxRetries() {
		GooglePlacesResiliencePolicy policy = new GooglePlacesResiliencePolicy(properties);
		ResourceAccessException ex = new ResourceAccessException("timeout");

		assertThat(policy.shouldRetry(0, ex)).isTrue();
		assertThat(policy.shouldRetry(1, ex)).isTrue();
		assertThat(policy.shouldRetry(2, ex)).isFalse();
	}

	@Test
	void recordFailure_shouldOpenCircuitAfterThreshold() {
		GooglePlacesResiliencePolicy policy = new GooglePlacesResiliencePolicy(properties);

		policy.recordFailure();
		assertThatCode(policy::ensureCircuitClosed).doesNotThrowAnyException();

		policy.recordFailure();
		assertThatThrownBy(policy::ensureCircuitClosed)
				.isInstanceOf(IllegalStateException.class)
				.hasMessageContaining("temporarily open");
	}

	@Test
	void recordSuccess_shouldCloseCircuitAfterOpen() {
		GooglePlacesResiliencePolicy policy = new GooglePlacesResiliencePolicy(properties);

		policy.recordFailure();
		policy.recordFailure();
		assertThatThrownBy(policy::ensureCircuitClosed).isInstanceOf(IllegalStateException.class);

		policy.recordSuccess();
		assertThatCode(policy::ensureCircuitClosed).doesNotThrowAnyException();
	}
}
