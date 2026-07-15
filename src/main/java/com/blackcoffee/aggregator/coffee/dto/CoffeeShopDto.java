package com.blackcoffee.aggregator.coffee.dto;

public record CoffeeShopDto(
		String id,
		String name,
		String address,
		Double latitude,
		Double longitude,
		Double rating,
		Integer userRatingCount,
		String mapsUrl
) {
}
