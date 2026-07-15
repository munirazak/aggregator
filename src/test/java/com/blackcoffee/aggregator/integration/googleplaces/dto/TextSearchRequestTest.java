package com.blackcoffee.aggregator.integration.googleplaces.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class TextSearchRequestTest {

	@Test
	void forTown_shouldBuildExpectedQueryAndPageSize() {
		TextSearchRequest request = TextSearchRequest.forTown("Petaling Jaya", 15);

		assertThat(request.textQuery()).isEqualTo("coffee shop in Petaling Jaya");
		assertThat(request.pageSize()).isEqualTo(15);
		assertThat(request.locationBias()).isNull();
	}

	@Test
	void forNearby_shouldBuildLocationBiasCircle() {
		TextSearchRequest request = TextSearchRequest.forNearby(3.1390, 101.6869, 3000, 20);

		assertThat(request.textQuery()).isEqualTo("coffee shop");
		assertThat(request.pageSize()).isEqualTo(20);
		assertThat(request.locationBias()).isNotNull();
		assertThat(request.locationBias().circle()).isNotNull();
		assertThat(request.locationBias().circle().center().latitude()).isEqualTo(3.1390);
		assertThat(request.locationBias().circle().center().longitude()).isEqualTo(101.6869);
		assertThat(request.locationBias().circle().radius()).isEqualTo(3000.0);
	}
}
