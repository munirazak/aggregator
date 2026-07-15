package com.blackcoffee.aggregator.coffee;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.blackcoffee.aggregator.coffee.dto.CoffeeShopDto;
import com.blackcoffee.aggregator.coffee.dto.CoffeeShopResponse;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CoffeeAggregationController.class)
class CoffeeAggregationControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private CoffeeAggregationService coffeeAggregationService;

	@Test
	void searchByTown_shouldReturnOk() throws Exception {
		CoffeeShopDto shop = new CoffeeShopDto("id-1", "Cafe A", "Addr", 3.1, 101.6, 4.5, 100, "https://maps");
		when(coffeeAggregationService.searchByTown("Shah Alam", 10))
				.thenReturn(new CoffeeShopResponse("Shah Alam", 1, List.of(shop)));

		mockMvc.perform(get("/api/v1/coffee-shops/search")
						.param("town", "Shah Alam")
						.param("limit", "10"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.town").value("Shah Alam"))
				.andExpect(jsonPath("$.total").value(1))
				.andExpect(jsonPath("$.shops[0].name").value("Cafe A"));
	}

	@Test
	void searchByTown_blankTown_shouldReturnBadRequest() throws Exception {
		mockMvc.perform(get("/api/v1/coffee-shops/search")
						.param("town", " ")
						.param("limit", "10"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void searchByTown_invalidLimit_shouldReturnBadRequest() throws Exception {
		mockMvc.perform(get("/api/v1/coffee-shops/search")
						.param("town", "Shah Alam")
						.param("limit", "0"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void searchNearby_invalidRadius_shouldReturnBadRequest() throws Exception {
		mockMvc.perform(get("/api/v1/coffee-shops/search/nearby")
						.param("lat", "3.139")
						.param("lng", "101.687")
						.param("radiusMeters", "10")
						.param("limit", "20"))
				.andExpect(status().isBadRequest());
	}
}
