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
public class PokemonWeaknessService {
    private static final String API_BASE_URL = "https://pokeapi.co/api/v2/";

    private final RestTemplate restTemplate;

    @Cacheable(value = "pokemonWeakness", key = "'type:' + #type")
    public PokemonResponse.Weakness getPokemonWeakness(String type) {
        try {
            String url = UriComponentsBuilder.fromUri(URI.create(API_BASE_URL + "type/" + type))
                    .toUriString();
            log.info("Getting Pokemon Weakness {}", url);
            JsonNode payload = restTemplate.getForObject(url, JsonNode.class);
            if (payload == null) {
                return null;
            }
            JsonNode doubleDamage = payload.path("damage_relations").path("double_damage_from");
            List<String> names = new ArrayList<>();
            if (doubleDamage.isArray()) {
                for (JsonNode entry : doubleDamage) {
                    JsonNode name = entry.path("name");
                    if (!name.isMissingNode()) {
                        names.add(name.asText());
                    }
                }
            }
            PokemonResponse.Weakness weakness = new PokemonResponse.Weakness();
            weakness.setTypes(names);
            return weakness;
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch Pokemon weakness", e);
        }
    }
}
