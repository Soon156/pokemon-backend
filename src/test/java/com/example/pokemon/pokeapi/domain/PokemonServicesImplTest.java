package com.example.pokemon.pokeapi.domain;

import com.example.pokemon.pokeapi.dto.PokemonResponse;
import com.example.pokemon.pokeapi.service.PokemonServicesImpl;
import com.example.pokemon.pokeapi.service.PokemonWeaknessService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


@RequiredArgsConstructor
@ExtendWith(MockitoExtension.class)
class PokemonServicesImplTest {

    private static final String API_BASE_URL = "https://pokeapi.co/api/v2/";
    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private PokemonWeaknessService pokemonWeaknessService;

    @Test
    void getPokemonListing_mapsDetailsAndWeaknesses() throws Exception {
        PokemonServicesImpl service = new PokemonServicesImpl(restTemplate, pokemonWeaknessService);

        String listingUrl = UriComponentsBuilder.fromUri(URI.create(API_BASE_URL + "pokemon"))
                .queryParam("offset", 0)
                .queryParam("limit", 2)
                .toUriString();

        PokemonResponse.ListingResponse listing = mock(PokemonResponse.ListingResponse.class);
        PokemonResponse.NamedResource result1 = mock(PokemonResponse.NamedResource.class);
        PokemonResponse.NamedResource result2 = mock(PokemonResponse.NamedResource.class);
        String detailUrl1 = API_BASE_URL + "pokemon/1/";
        String detailUrl2 = API_BASE_URL + "pokemon/2/";
        when(result1.getUrl()).thenReturn(detailUrl1);
        when(result2.getUrl()).thenReturn(detailUrl2);
        when(listing.getResults()).thenReturn(List.of(result1, result2));
        when(restTemplate.getForObject(listingUrl, PokemonResponse.ListingResponse.class)).thenReturn(listing);

        JsonNode detail1 = jsonNode("{\"name\":\"bulbasaur\",\"sprites\":{\"front_default\":\"front1\",\"back_default\":\"back1\"},\"types\":[{\"type\":{\"name\":\"grass\"}},{\"type\":{\"name\":\"poison\"}}]}");
        JsonNode detail2 = jsonNode("{\"name\":\"ivysaur\",\"sprites\":{\"front_default\":\"front2\",\"back_default\":\"back2\"},\"types\":[{\"type\":{\"name\":\"grass\"}}]}");
        when(restTemplate.getForObject(detailUrl1, JsonNode.class)).thenReturn(detail1);
        when(restTemplate.getForObject(detailUrl2, JsonNode.class)).thenReturn(detail2);

        when(pokemonWeaknessService.getPokemonWeakness("grass"))
                .thenReturn(weaknessOf("fire", "ice"));
        when(pokemonWeaknessService.getPokemonWeakness("poison"))
                .thenReturn(weaknessOf("ground", "psychic"));

        PokemonResponse response = service.getPokemonListing(0, 2);

        assertThat(response.getOffset()).isEqualTo(0);
        assertThat(response.getLimit()).isEqualTo(2);
        assertThat(response.getDetails()).hasSize(2);

        PokemonResponse.PokemonDetails first = response.getDetails().get(0);
        assertThat(first.getName()).isEqualTo("bulbasaur");
        assertThat(first.getFront_image_url()).isEqualTo("front1");
        assertThat(first.getBack_image_url()).isEqualTo("back1");
        assertThat(first.getTypes()).containsExactly("grass", "poison");
        assertThat(first.getWeakness().getTypes()).containsExactlyInAnyOrder("fire", "ice", "ground", "psychic");

        PokemonResponse.PokemonDetails second = response.getDetails().get(1);
        assertThat(second.getName()).isEqualTo("ivysaur");
        assertThat(second.getTypes()).containsExactly("grass");
        assertThat(second.getWeakness().getTypes()).containsExactlyInAnyOrder("fire", "ice");

    }

    @Test
    void getPokemonListing_returnsEmptyDetailsWhenListingMissing() {
        PokemonServicesImpl service = new PokemonServicesImpl(restTemplate, pokemonWeaknessService);

        String listingUrl = UriComponentsBuilder.fromUri(URI.create(API_BASE_URL + "pokemon"))
                .queryParam("offset", 5)
                .queryParam("limit", 1)
                .toUriString();
        when(restTemplate.getForObject(listingUrl, PokemonResponse.ListingResponse.class)).thenReturn(null);

        PokemonResponse response = service.getPokemonListing(5, 1);

        assertThat(response.getOffset()).isEqualTo(5);
        assertThat(response.getLimit()).isEqualTo(1);
        assertThat(response.getDetails()).isEmpty();

    }

    private static JsonNode jsonNode(String value) throws Exception {
        return MAPPER.readTree(value);
    }

    private static PokemonResponse.Weakness weaknessOf(String... types) {
        PokemonResponse.Weakness weakness = new PokemonResponse.Weakness();
        weakness.setTypes(List.of(types));
        return weakness;
    }
}
