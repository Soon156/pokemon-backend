package com.example.pokemon.pokeapi.controller;

import com.example.pokemon.pokeapi.dto.PokemonResponse;
import com.example.pokemon.pokeapi.service.PokemonServices;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class PokemonController {
    private final PokemonServices pokemonServices;

    @GetMapping("/api/pokemon")
    public PokemonResponse listSchemas(
            @RequestParam(defaultValue = "0") int offset,
            @RequestParam(defaultValue = "20") int limit
    ) {
        return pokemonServices.getPokemonListing(offset, limit);
    }

}
