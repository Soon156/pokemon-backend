package com.example.pokemon.pokeapi.service;

import com.example.pokemon.pokeapi.dto.PokemonResponse;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PokemonRegionService {
    private static final String API_BASE_URL = "https://pokeapi.co/api/v2/";

    private final RestTemplate restTemplate;

    @Cacheable(value = "pokemonLocation", key = "'pokemonName:' + #pokemonName")
    public List<String> getPokemonRegions(String pokemonName) {
        try {
            String url = UriComponentsBuilder.fromUri(URI.create(API_BASE_URL + "pokemon/" + pokemonName + "/encounters"))
                    .toUriString();
            log.info("Getting Pokemon Location {}", url);
            JsonNode payload = restTemplate.getForObject(url, JsonNode.class);
            if (payload == null) {
                return null;
            }

            List<String> regionList = new ArrayList<>();
            for (JsonNode encounter : payload) {
                JsonNode locationArea = encounter.get("location_area");

                if (locationArea != null && locationArea.has("name")) {
                    String areaName = locationArea.get("name").asText();
                    regionList.add(areaName);
                }
            }
            return regionList;
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch Pokemon weakness", e);
        }
    }
}
