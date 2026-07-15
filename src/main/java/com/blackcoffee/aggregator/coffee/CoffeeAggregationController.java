package com.blackcoffee.aggregator.coffee;

import com.blackcoffee.aggregator.coffee.dto.CoffeeShopResponse;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/v1/coffee-shops")
public class CoffeeAggregationController {

	private static final Logger log = LoggerFactory.getLogger(CoffeeAggregationController.class);

	private final CoffeeAggregationService coffeeAggregationService;

	public CoffeeAggregationController(CoffeeAggregationService coffeeAggregationService) {
		this.coffeeAggregationService = coffeeAggregationService;
	}

	@GetMapping("/search")
	public CoffeeShopResponse searchByTown(
			@RequestParam("town")
			@NotBlank(message = "Town name must not be blank.") String townName,
			@RequestParam(name = "limit", defaultValue = "20")
			@Min(value = 1, message = "limit must be at least 1.")
			@Max(value = 50, message = "limit must not exceed 50.") int limit
	) {
		log.info("Town search requested: town='{}', limit={}", townName, limit);
		return coffeeAggregationService.searchByTown(townName.trim(), limit);
	}

	@GetMapping("/search/nearby")
	public CoffeeShopResponse searchNearby(
			@RequestParam("lat") @NotNull Double latitude,
			@RequestParam("lng") @NotNull Double longitude,
			@RequestParam(name = "radiusMeters", defaultValue = "3000")
			@Min(value = 100, message = "radiusMeters must be at least 100.")
			@Max(value = 50000, message = "radiusMeters must not exceed 50000.") int radiusMeters,
			@RequestParam(name = "limit", defaultValue = "20")
			@Min(value = 1, message = "limit must be at least 1.")
			@Max(value = 50, message = "limit must not exceed 50.") int limit
	) {
		log.info(
				"Nearby search requested: lat={}, lng={}, radiusMeters={}, limit={}",
				latitude,
				longitude,
				radiusMeters,
				limit
		);
		return coffeeAggregationService.searchNearby(latitude, longitude, radiusMeters, limit);
	}
}
