package com.blackcoffee.aggregator.integration.googleplaces.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record TextSearchResponse(List<PlaceResult> places) {
	@JsonIgnoreProperties(ignoreUnknown = true)
	public record PlaceResult(
			String id,
			DisplayName displayName,
			String formattedAddress,
			Location location,
			Double rating,
			Integer userRatingCount,
			String googleMapsUri
	) {
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	public record DisplayName(String text) {
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	public record Location(Double latitude, Double longitude) {
	}
}
