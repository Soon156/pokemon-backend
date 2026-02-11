package com.example.pokemon.pokeapi.service;

import com.example.pokemon.pokeapi.dto.PokemonResponse;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.web.client.RestTemplate;

import lombok.extern.slf4j.Slf4j;

import java.net.URI;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class PokemonServicesImpl implements PokemonServices {

    private static final String API_BASE_URL = "https://pokeapi.co/api/v2/";
    private final RestTemplate restTemplate;
    private final PokemonWeaknessService pokemonWeaknessService;
    private final PokemonRegionService pokemonRegionService;

    @Override
    @Cacheable(value = "pokemonListing", key = "'offset:' + #offset + ':limit:' + #limit")
    public PokemonResponse getPokemonListing(int offset, int limit) {
        try {
            String url = UriComponentsBuilder.fromUri(URI.create(API_BASE_URL + "pokemon"))
                    .queryParam("offset", offset)
                    .queryParam("limit", limit)
                    .toUriString();
            log.info("Getting Pokemon List {}", url);
            PokemonResponse.ListingResponse listing = restTemplate.getForObject(url, PokemonResponse.ListingResponse.class);
            PokemonResponse response = new PokemonResponse();
            response.setOffset(offset);
            response.setLimit(limit);
            if (listing == null || listing.getResults() == null) {
                response.setDetails(new ArrayList<>());
                return response;
            }

            List<JsonNode> details = new ArrayList<>();
            for (PokemonResponse.NamedResource result : listing.getResults()) {
                JsonNode detail = fetchDetail(result.getUrl());
                if (detail != null) {
                    details.add(detail);
                }
            }
            response.setDetails(mapDetails(details));
            return response;
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch Pokemon listing", e);
        }
    }

    private JsonNode fetchDetail(String url) {
        return restTemplate.getForObject(url, JsonNode.class);
    }

    private List<PokemonResponse.PokemonDetails> mapDetails(List<JsonNode> details) {
        List<PokemonResponse.PokemonDetails> mapped = new ArrayList<>();
        for (JsonNode detail : details) {
            mapped.add(mapDetail(detail));
        }
        return mapped;
    }

    private PokemonResponse.PokemonDetails mapDetail(JsonNode detail) {
        PokemonResponse.PokemonDetails pokemonDetails = new PokemonResponse.PokemonDetails();
        pokemonDetails.setName(detail.path("name").asText());
        JsonNode sprites = detail.path("sprites");
        pokemonDetails.setFront_image_url(sprites.path("front_default").asText(null));
        pokemonDetails.setBack_image_url(sprites.path("back_default").asText(null));

        List<String> types = extractTypes(detail);
        pokemonDetails.setTypes(types);
        pokemonDetails.setWeakness(buildWeakness(types));
        pokemonDetails.setRegion(pokemonRegionService.getPokemonRegions(pokemonDetails.getName()));
        return pokemonDetails;
    }

    private List<String> extractTypes(JsonNode detail) {
        List<String> types = new ArrayList<>();
        JsonNode typesNode = detail.path("types");
        if (typesNode.isArray()) {
            for (JsonNode typeNode : typesNode) {
                JsonNode typeName = typeNode.path("type").path("name");
                if (!typeName.isMissingNode()) {
                    types.add(typeName.asText());
                }
            }
        }
        return types;
    }

    private PokemonResponse.Weakness buildWeakness(List<String> types) {
        if (types == null || types.isEmpty()) {
            return null;
        }
        Set<String> weaknessSet = new LinkedHashSet<>();
        for (String type : types) {
            PokemonResponse.Weakness weakness = pokemonWeaknessService.getPokemonWeakness(type);
            if (weakness != null && weakness.getTypes() != null) {
                weaknessSet.addAll(weakness.getTypes());
            }
        }
        PokemonResponse.Weakness weakness = new PokemonResponse.Weakness();
        weakness.setTypes(new ArrayList<>(weaknessSet));
        return weakness;
    }
}
