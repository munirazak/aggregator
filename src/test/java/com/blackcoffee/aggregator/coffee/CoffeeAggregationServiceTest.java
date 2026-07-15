package com.blackcoffee.aggregator.coffee;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.blackcoffee.aggregator.coffee.dto.CoffeeShopResponse;
import com.blackcoffee.aggregator.integration.googleplaces.GooglePlacesClient;
import com.blackcoffee.aggregator.integration.googleplaces.dto.TextSearchResponse;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CoffeeAggregationServiceTest {

	@Mock
	private GooglePlacesClient googlePlacesClient;

	@InjectMocks
	private CoffeeAggregationService coffeeAggregationService;

	@Test
	void searchByTown_shouldMapAndLimitResults() {
		TextSearchResponse.PlaceResult place1 = new TextSearchResponse.PlaceResult(
				"id-1",
				new TextSearchResponse.DisplayName("Cafe One"),
				"Address One",
				new TextSearchResponse.Location(3.1, 101.6),
				4.6,
				120,
				"https://maps.google.com/?q=1"
		);
		TextSearchResponse.PlaceResult place2 = new TextSearchResponse.PlaceResult(
				"id-2",
				new TextSearchResponse.DisplayName("Cafe Two"),
				"Address Two",
				new TextSearchResponse.Location(3.2, 101.7),
				4.4,
				80,
				"https://maps.google.com/?q=2"
		);
		when(googlePlacesClient.searchCoffeeShopsByTown("Shah Alam", 1))
				.thenReturn(new TextSearchResponse(List.of(place1, place2)));

		CoffeeShopResponse response = coffeeAggregationService.searchByTown("Shah Alam", 1);

		assertThat(response.town()).isEqualTo("Shah Alam");
		assertThat(response.total()).isEqualTo(1);
		assertThat(response.shops()).hasSize(1);
		assertThat(response.shops().get(0).name()).isEqualTo("Cafe One");
		verify(googlePlacesClient).searchCoffeeShopsByTown("Shah Alam", 1);
	}

	@Test
	void searchByTown_shouldHandleNullPlaces() {
		when(googlePlacesClient.searchCoffeeShopsByTown("Subang Jaya", 10))
				.thenReturn(new TextSearchResponse(null));

		CoffeeShopResponse response = coffeeAggregationService.searchByTown("Subang Jaya", 10);

		assertThat(response.town()).isEqualTo("Subang Jaya");
		assertThat(response.total()).isZero();
		assertThat(response.shops()).isEmpty();
	}

	@Test
	void searchNearby_shouldFormatGpsTownAndMapNullLocation() {
		TextSearchResponse.PlaceResult place = new TextSearchResponse.PlaceResult(
				"id-3",
				new TextSearchResponse.DisplayName("Cafe Near"),
				"Address Near",
				null,
				4.2,
				50,
				"https://maps.google.com/?q=3"
		);
		when(googlePlacesClient.searchCoffeeShopsNearby(3.139, 101.687, 3000, 10))
				.thenReturn(new TextSearchResponse(List.of(place)));

		CoffeeShopResponse response = coffeeAggregationService.searchNearby(3.139, 101.687, 3000, 10);

		assertThat(response.town()).isEqualTo("GPS(3.139,101.687)");
		assertThat(response.total()).isEqualTo(1);
		assertThat(response.shops().get(0).latitude()).isNull();
		assertThat(response.shops().get(0).longitude()).isNull();
	}
}
