package com.example.pokemon;

import com.example.pokemon.pokeapi.dto.PokemonResponse;
import com.example.pokemon.pokeapi.service.PokemonServices;
import com.example.pokemon.pokeapi.service.PokemonWeaknessService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@SpringBootTest
class PokemonApplicationTests {

	@Autowired
	private CacheManager cacheManager;

	@Autowired
	private PokemonServices pokemonServices;

	@MockitoBean
	private RestTemplate restTemplate;

	@MockitoBean
	private PokemonWeaknessService pokemonWeaknessService;

	@Test
	void contextLoads() {
	}

	@Test
	void cachesExist() {
		Cache listingCache = cacheManager.getCache("pokemonListing");
		Cache weaknessCache = cacheManager.getCache("pokemonWeakness");
		assertNotNull(listingCache, "pokemonListing cache should be configured");
		assertNotNull(weaknessCache, "pokemonWeakness cache should be configured");
	}

	@Test
	void listingCallWarmsCache() throws Exception {
		ObjectMapper mapper = new ObjectMapper();
		Map<String, Object> listingMap = Map.of(
				"results", List.of(
						Map.of("name", "bulbasaur", "url", "https://pokeapi.co/api/v2/pokemon/1")
				)
		);
		PokemonResponse.ListingResponse listingResponse = mapper.convertValue(listingMap, PokemonResponse.ListingResponse.class);
		when(restTemplate.getForObject(ArgumentMatchers.contains("/pokemon?"), ArgumentMatchers.eq(PokemonResponse.ListingResponse.class)))
				.thenReturn(listingResponse);

		Map<String, Object> detailMap = Map.of(
				"name", "bulbasaur",
				"sprites", Map.of("front_default", "front.png", "back_default", "back.png"),
				"types", List.of(
						Map.of("type", Map.of("name", "grass"))
				)
		);
		JsonNode detailNode = mapper.valueToTree(detailMap);
		when(restTemplate.getForObject(ArgumentMatchers.contains("/pokemon/1"), ArgumentMatchers.eq(JsonNode.class)))
				.thenReturn(detailNode);

		PokemonResponse.Weakness weakness = new PokemonResponse.Weakness();
		weakness.setTypes(List.of("fire"));
		when(pokemonWeaknessService.getPokemonWeakness("grass")).thenReturn(weakness);

		PokemonResponse response = pokemonServices.getPokemonListing(0, 1);
		assertNotNull(response);
		assertEquals(1, response.getDetails().size());

		Cache listingCache = cacheManager.getCache("pokemonListing");
		assertNotNull(listingCache.get("offset:0:limit:1"));
	}

}
