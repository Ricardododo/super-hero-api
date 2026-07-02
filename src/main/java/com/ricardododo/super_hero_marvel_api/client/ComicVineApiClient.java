package com.ricardododo.super_hero_marvel_api.client;

import com.ricardododo.super_hero_marvel_api.dto.ComicVineApiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class ComicVineApiClient {

    private final RestTemplate restTemplate;

    @Value("${comicvine.base.url}")
    private String baseUrl;

    @Value("${comicvine.api.key}")
    private String apiKey;

    @Value("${comicvine.format}")
    private String format;

    //inyeccion del bean de RestTemplateConfig
    public ComicVineApiClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    //Busca personajes por nombre (coincidencia parcial)

    public ComicVineApiResponse searchCharacters(String name, Integer limit, Integer offset) {
        String url = UriComponentsBuilder.fromHttpUrl(baseUrl + "/characters")
                .queryParam("api_key", apiKey)
                .queryParam("format", format)
                .queryParam("filter", "name:" + name)
                .queryParam("limit", limit != null ? limit : 20)
                .queryParam("offset", offset != null ? offset : 0)
                .toUriString();

        // El tipo de respuesta será ComicVineApiResponse con una lista de ComicVineCharacterDto
        return restTemplate.getForObject(url, ComicVineApiResponse.class);
    }

    //Obtiene un personaje por ID

    public ComicVineApiResponse getCharacterById(String id) {
        if (id == null || id.isEmpty() || "undefined".equals(id) || "null".equals(id)) {
            throw new IllegalArgumentException("ID de personaje inválido: " + id);
        }
        String normalizedId = normalizeCharacterId(id);
        String url = UriComponentsBuilder.fromHttpUrl(baseUrl + "/character/" + normalizedId)
                .queryParam("api_key", apiKey)
                .queryParam("format", format)
                .toUriString();
        System.out.println("URL generada: " + url);

        return restTemplate.getForObject(url, ComicVineApiResponse.class);
    }

    private String normalizeCharacterId(String id) {
        // Si ya tiene prefijo (ej: "4005-1020"), lo devolvemos tal cual
        if (id.contains("-")) {
            return id;
        }
        // Si es numérico (ej: "1020"), le agregamos el prefijo "4005-"
        try {
            Long.parseLong(id); // Verificar que es numérico
            return "4005-" + id;
        } catch (NumberFormatException e) {
            // Si no es numérico ni tiene prefijo, devolvemos tal cual (fallará, pero mejor que lanzar excepción)
            return id;
        }
    }
}
