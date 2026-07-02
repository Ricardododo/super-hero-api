package com.ricardododo.super_hero_marvel_api.controller;

import com.ricardododo.super_hero_marvel_api.entity.Favorite;
import com.ricardododo.super_hero_marvel_api.entity.User;
import com.ricardododo.super_hero_marvel_api.repository.UserRepository;
import com.ricardododo.super_hero_marvel_api.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    @Autowired
    private UserRepository userRepository;

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }

    @GetMapping
    public ResponseEntity<List<Favorite>> getUserFavorites() {
        User user = getCurrentUser();
        return ResponseEntity.ok(favoriteService.getFavoritesByUser(user));
    }

    @PostMapping("/{characterId}")
    public ResponseEntity<?> toggleFavorite(
            @PathVariable String characterId,
            @RequestParam(required = false) String name) {
        User user = getCurrentUser();
        Favorite result = favoriteService.toggleFavorite(user, characterId, name);
        if (result == null) {
            return ResponseEntity.ok("Favorito eliminado");
        } else {
            return ResponseEntity.ok("Favorito añadido");
        }
    }
}
