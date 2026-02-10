package com.example.pokemon.pokeapi.service;

import com.example.pokemon.pokeapi.dto.PokemonResponse;


public interface PokemonServices {
    PokemonResponse getPokemonListing(int offset, int limit);
}
