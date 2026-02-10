# Pokemon Cache & List (Exact Line Implementation)

## Overview
- Spring Boot backend that keeps a warm cache of PokeAPI data (listing + weaknesses) so repeated requests stay fast and affordable.
- Frontend clients can render an infinite scroll list from the cached data; each entry exposes the default sprites, name, types, and computed weaknesses provided by the backend.

## API (Exact Behavior)
- `GET /api/pokemon`
  - Query parameters: `offset` (defaults to `0`) and `limit` (defaults to `20`).
  - Response shape mirrors `PokemonResponse`: `offset`, `limit`, and `details`.
  - Each `PokemonDetails` entry contains `name`, `front_image_url`, `back_image_url`, `types`, and a `weakness` object whose `types` list aggregates every type's `double_damage_from` names.
  - All data comes from `RestTemplate` calls to `https://pokeapi.co/api/v2/pokemon` plus the detail URLs returned by that endpoint.

## Backend Behavior
- `PokemonServicesImpl#getPokemonListing` fetches paginated listings, obtains each detail payload, maps sprites/types/weaknesses, and caches the result in `pokemonListing` keyed by the request's `offset`/`limit`.
- `PokemonWeaknessService#getPokemonWeakness` caches per-type weakness lists in `pokemonWeakness` by calling `/type/{type}` and collecting the `damage_relations.double_damage_from` names.
- `PokemonCacheRefresher` runs every `${pokemon.cache.refresh-interval-ms}` milliseconds (default 300000). It optionally clears the caches, then iterates over `${pokemon.cache.page-count}` pages of `${pokemon.cache.page-limit}` entries, invoking `getPokemonListing` for each page to warm the cache.
- The scheduled refresh and caches rely on Spring's `CacheManager`, so whatever cache implementation appears on the classpath (simple in-memory by default) is used.

## Configuration
- Defaults are defined in `src/main/resources/application.properties`:
  ```
  spring.application.name=pokemon
  pokemon.cache.refresh-interval-ms=300000
  pokemon.cache.page-limit=20
  pokemon.cache.page-count=5
  pokemon.cache.evict-before-refresh=true
  ```
- Override these properties through environment variables or any Spring property source to tune refresh cadence, page count, page size, or eviction behavior.

## Running
- Build with Maven: `./mvnw package`
- Run the generated jar (for example `java -jar target/pokemon-*.jar`) after providing any required Spring environment properties.
- Point the frontend or other clients at `/api/pokemon` and rely on the backend for caching, weakness enrichment, and scheduled warming.

## Notes
- Sprites, types, and weaknesses are derived directly from PokeAPI payloads; region metadata is omitted because the upstream source spans many games without a definitive value.
- Types and weaknesses are exposed as lists (not comma-separated strings) so clients can format them as desired.
