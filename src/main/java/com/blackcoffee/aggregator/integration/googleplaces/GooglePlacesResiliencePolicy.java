package com.blackcoffee.aggregator.integration.googleplaces;

import com.blackcoffee.aggregator.config.GooglePlacesProperties;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicInteger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

@Component
public class GooglePlacesResiliencePolicy {

	private static final Logger log = LoggerFactory.getLogger(GooglePlacesResiliencePolicy.class);

	private final GooglePlacesProperties properties;
	private final AtomicInteger consecutiveFailures = new AtomicInteger(0);
	private volatile Instant circuitOpenUntil = Instant.EPOCH;

	public GooglePlacesResiliencePolicy(GooglePlacesProperties properties) {
		this.properties = properties;
	}

	public void ensureCircuitClosed() {
		if (Instant.now().isBefore(circuitOpenUntil)) {
			log.warn("Rejecting Google Places request because circuit is open until {}", circuitOpenUntil);
			throw new IllegalStateException("Google Places circuit is temporarily open due to repeated failures.");
		}
	}

	public boolean shouldRetry(int attempt, RestClientException ex) {
		return attempt < properties.maxRetries();
	}

	public void beforeRetryBackoff() {
		log.debug("Waiting {} ms before retrying Google Places API call", properties.retryBackoffMs());
		try {
			Thread.sleep(properties.retryBackoffMs());
		} catch (InterruptedException ex) {
			Thread.currentThread().interrupt();
			throw new IllegalStateException("Retry sleep interrupted.", ex);
		}
	}

	public void recordSuccess() {
		consecutiveFailures.set(0);
		circuitOpenUntil = Instant.EPOCH;
	}

	public void recordFailure() {
		int failures = consecutiveFailures.incrementAndGet();
		if (failures >= properties.circuitFailureThreshold()) {
			circuitOpenUntil = Instant.now().plusMillis(properties.circuitOpenMs());
			consecutiveFailures.set(0);
			log.warn(
					"Google Places circuit opened after {} consecutive failures; open until {}",
					properties.circuitFailureThreshold(),
					circuitOpenUntil
			);
		}
	}
}
