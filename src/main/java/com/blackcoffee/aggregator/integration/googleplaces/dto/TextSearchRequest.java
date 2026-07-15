package com.blackcoffee.aggregator.integration.googleplaces.dto;

public record TextSearchRequest(
		String textQuery,
		Integer pageSize,
		LocationBias locationBias
) {
	public static TextSearchRequest forTown(String townName, int pageSize) {
		return new TextSearchRequest("coffee shop in " + townName, pageSize, null);
	}

	public static TextSearchRequest forNearby(double latitude, double longitude, int radiusMeters, int pageSize) {
		Circle circle = new Circle(new LatLng(latitude, longitude), (double) radiusMeters);
		return new TextSearchRequest("coffee shop", pageSize, new LocationBias(circle));
	}

	public record LocationBias(Circle circle) {
	}

	public record Circle(LatLng center, Double radius) {
	}

	public record LatLng(Double latitude, Double longitude) {
	}
}
