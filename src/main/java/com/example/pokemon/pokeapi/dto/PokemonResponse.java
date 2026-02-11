package com.example.pokemon.pokeapi.dto;

import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
public class PokemonResponse {
    private Integer offset;
    private Integer limit;
    private List<PokemonDetails> details;

    @Getter
    public static class ListingResponse{
        private Integer count;
        private String next;
        private String previous;
        private List<NamedResource> results;
    }

    @Getter
    public static class NamedResource {
        private String name;
        private String url;
    }

    @Getter
    @Setter
    public static class PokemonDetails {
        private String front_image_url;
        private String back_image_url;
        private List<String> region;
        private String name;
        private List<String> types;
        private Weakness weakness;
    }

    @Getter
    @Setter
    public static class Weakness{
        private List<String> types;
    }
}
