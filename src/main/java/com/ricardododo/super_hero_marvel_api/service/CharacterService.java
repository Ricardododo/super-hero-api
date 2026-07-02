package com.ricardododo.super_hero_marvel_api.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ricardododo.super_hero_marvel_api.client.ComicVineApiClient;
import com.ricardododo.super_hero_marvel_api.dto.ComicVineApiResponse;
import com.ricardododo.super_hero_marvel_api.dto.ComicVineCharacterDto;
import com.ricardododo.super_hero_marvel_api.entity.SearchHistory;
import com.ricardododo.super_hero_marvel_api.entity.User;
import com.ricardododo.super_hero_marvel_api.repository.SearchHistoryRepository;
import com.ricardododo.super_hero_marvel_api.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Service
public class CharacterService {

    @Autowired
    private ComicVineApiClient comicVineApiClient;

    @Autowired
    private SearchHistoryRepository searchHistoryRepository;

    @Autowired
    private UserRepository userRepository;

    public ComicVineApiResponse searchCharacters(String name, Integer limit, Integer offset) {
        // Guardar en historial si el usuario está autenticado
        saveSearchHistory(name);

        return comicVineApiClient.searchCharacters(name, limit, offset);
    }

    public ComicVineApiResponse getCharacterById(String id) {
        return comicVineApiClient.getCharacterById(id);
    }

    private void saveSearchHistory(String searchTerm) {
        try {
            // Obtener usuario autenticado desde el contexto de seguridad
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (principal instanceof UserDetails) {
                String email = ((UserDetails) principal).getUsername();
                User user = userRepository.findByEmail(email).orElse(null);
                if (user != null) {
                    SearchHistory history = new SearchHistory();
                    history.setUser(user);
                    history.setSearchTerm(searchTerm);
                    history.setSearchDate(LocalDateTime.now());
                    searchHistoryRepository.save(history);
                }
            }
        } catch (Exception e) {
            // Si falla, no interrumpir la petición
            System.err.println("Error guardando historial: " + e.getMessage());
        }
    }
    //metodo helper para convertir results a lista de ComicVineCharacterDto
    public List<ComicVineCharacterDto> extractCharacterList(ComicVineApiResponse response) {
        if (response.getStatus_code() == 1 && response.getResults() instanceof List) {
            // Deserializar la lista de objetos a ComicVineCharacterDto
            ObjectMapper mapper = new ObjectMapper();
            return mapper.convertValue(response.getResults(),
                    new TypeReference<List<ComicVineCharacterDto>>() {});
        }
        return Collections.emptyList();
    }
}
