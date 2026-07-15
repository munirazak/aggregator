package com.blackcoffee.aggregator.coffee;

import com.blackcoffee.aggregator.coffee.dto.CoffeeShopDto;
import com.blackcoffee.aggregator.coffee.dto.CoffeeShopResponse;
import com.blackcoffee.aggregator.integration.googleplaces.GooglePlacesClient;
import com.blackcoffee.aggregator.integration.googleplaces.dto.TextSearchResponse;
import java.util.Collections;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class CoffeeAggregationService {

	private static final Logger log = LoggerFactory.getLogger(CoffeeAggregationService.class);

	private final GooglePlacesClient googlePlacesClient;

	public CoffeeAggregationService(GooglePlacesClient googlePlacesClient) {
		this.googlePlacesClient = googlePlacesClient;
	}

	@Cacheable(cacheNames = "coffeeByTown", key = "#townName + ':' + #limit")
	public CoffeeShopResponse searchByTown(String townName, int limit) {
		log.debug("Fetching coffee shops for town='{}' with limit={}", townName, limit);
		TextSearchResponse response = googlePlacesClient.searchCoffeeShopsByTown(townName, limit);
		List<CoffeeShopDto> shops = mapShops(response, limit);
		log.info("Town search completed: town='{}', results={}", townName, shops.size());
		return new CoffeeShopResponse(townName, shops.size(), shops);
	}

	@Cacheable(cacheNames = "coffeeByGeo", key = "#latitude + ':' + #longitude + ':' + #radiusMeters + ':' + #limit")
	public CoffeeShopResponse searchNearby(double latitude, double longitude, int radiusMeters, int limit) {
		log.debug(
				"Fetching nearby coffee shops: lat={}, lng={}, radiusMeters={}, limit={}",
				latitude,
				longitude,
				radiusMeters,
				limit
		);
		TextSearchResponse response = googlePlacesClient.searchCoffeeShopsNearby(latitude, longitude, radiusMeters, limit);
		List<CoffeeShopDto> shops = mapShops(response, limit);
		log.info(
				"Nearby search completed: lat={}, lng={}, radiusMeters={}, results={}",
				latitude,
				longitude,
				radiusMeters,
				shops.size()
		);
		return new CoffeeShopResponse("GPS(" + latitude + "," + longitude + ")", shops.size(), shops);
	}

	private List<CoffeeShopDto> mapShops(TextSearchResponse response, int limit) {
		List<CoffeeShopDto> shops = response.places() == null
				? Collections.emptyList()
				: response.places().stream().map(this::mapShop).limit(limit).toList();
		return shops;
	}

	private CoffeeShopDto mapShop(TextSearchResponse.PlaceResult place) {
		Double latitude = place.location() != null ? place.location().latitude() : null;
		Double longitude = place.location() != null ? place.location().longitude() : null;
		String name = place.displayName() != null ? place.displayName().text() : null;

		return new CoffeeShopDto(
				place.id(),
				name,
				place.formattedAddress(),
				latitude,
				longitude,
				place.rating(),
				place.userRatingCount(),
				place.googleMapsUri()
		);
	}
}
