package com.blackcoffee.aggregator.integration.googleplaces;

import com.blackcoffee.aggregator.config.GooglePlacesProperties;
import com.blackcoffee.aggregator.integration.googleplaces.dto.TextSearchRequest;
import com.blackcoffee.aggregator.integration.googleplaces.dto.TextSearchResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class GooglePlacesClient {

	private static final Logger log = LoggerFactory.getLogger(GooglePlacesClient.class);

	private final RestClient restClient;
	private final GooglePlacesProperties properties;
	private final GooglePlacesResiliencePolicy resiliencePolicy;

	public GooglePlacesClient(GooglePlacesProperties properties, GooglePlacesResiliencePolicy resiliencePolicy) {
		SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
		requestFactory.setConnectTimeout(properties.connectTimeoutMs());
		requestFactory.setReadTimeout(properties.readTimeoutMs());
		this.restClient = RestClient.builder()
				.baseUrl(properties.baseUrl())
				.requestFactory(requestFactory)
				.build();
		this.properties = properties;
		this.resiliencePolicy = resiliencePolicy;
	}

	public TextSearchResponse searchCoffeeShopsByTown(String townName, int limit) {
		return executeSearch(TextSearchRequest.forTown(townName, limit));
	}

	public TextSearchResponse searchCoffeeShopsNearby(double latitude, double longitude, int radiusMeters, int limit) {
		return executeSearch(TextSearchRequest.forNearby(latitude, longitude, radiusMeters, limit));
	}

	private TextSearchResponse executeSearch(TextSearchRequest request) {
		if (!properties.hasApiKey()) {
			log.error("Google Places API key is not configured");
			throw new IllegalStateException("GOOGLE_PLACES_API_KEY is not configured.");
		}

		resiliencePolicy.ensureCircuitClosed();
		log.debug("Calling Google Places searchText API");

		for (int attempt = 0; ; attempt++) {
			try {
				TextSearchResponse response = restClient.post()
						.uri("/v1/places:searchText")
						.contentType(MediaType.APPLICATION_JSON)
						.header("X-Goog-Api-Key", properties.apiKey())
						.header("X-Goog-FieldMask", properties.fieldMask())
						.body(request)
						.retrieve()
						.body(TextSearchResponse.class);
				resiliencePolicy.recordSuccess();
				int resultCount = response == null || response.places() == null ? 0 : response.places().size();
				log.debug("Google Places API call succeeded with {} places", resultCount);
				return response == null ? new TextSearchResponse(null) : response;
			} catch (RestClientException ex) {
				if (resiliencePolicy.shouldRetry(attempt, ex)) {
					log.warn(
							"Google Places API call failed on attempt {} of {}; retrying",
							attempt + 1,
							properties.maxRetries() + 1,
							ex
					);
					resiliencePolicy.beforeRetryBackoff();
					continue;
				}
				log.error("Google Places API call failed after {} attempts", attempt + 1, ex);
				resiliencePolicy.recordFailure();
				throw new IllegalStateException("Failed to fetch data from Google Places API after retries.", ex);
			}
		}
	}
}
