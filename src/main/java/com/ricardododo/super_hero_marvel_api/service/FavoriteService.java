package com.ricardododo.super_hero_marvel_api.service;

import com.ricardododo.super_hero_marvel_api.entity.Favorite;
import com.ricardododo.super_hero_marvel_api.entity.User;
import com.ricardododo.super_hero_marvel_api.repository.FavoriteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class FavoriteService {

    @Autowired
    private FavoriteRepository favoriteRepository;

    public List<Favorite> getFavoritesByUser(User user) {
        return favoriteRepository.findByUser(user);
    }

    public Favorite toggleFavorite(User user, String characterId, String characterName) {
        Optional<Favorite> existing = favoriteRepository.findByUserAndMarvelCharacterId(user, characterId);
        if (existing.isPresent()) {
            favoriteRepository.delete(existing.get());
            return null;
        } else {
            Favorite newFavorite = new Favorite();
            newFavorite.setUser(user);
            newFavorite.setMarvelCharacterId(characterId);
            newFavorite.setCharacterName(characterName != null ? characterName : "Personaje");
            return favoriteRepository.save(newFavorite);
        }
    }
}
