package com.blackcoffee.aggregator.coffee.dto;

import java.util.List;

public record CoffeeShopResponse(
		String town,
		int total,
		List<CoffeeShopDto> shops
) {
}
