package com.ricardododo.super_hero_marvel_api.controller;

import com.ricardododo.super_hero_marvel_api.dto.ComicVineApiResponse;
import com.ricardododo.super_hero_marvel_api.service.CharacterService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/characters")
public class CharacterController {

    @Autowired
    private CharacterService characterService;

    @Operation(summary = "Buscar personajes por nombre")
    @GetMapping
    public ResponseEntity<?> searchCharacters(
            @RequestParam String name,
            @RequestParam(defaultValue = "20") Integer limit,
            @RequestParam(defaultValue = "0") Integer offset) {
        ComicVineApiResponse response = characterService.searchCharacters(name, limit, offset);
        if (response.getStatus_code() == 1) {
            // Éxito: devolver la respuesta completa
            return ResponseEntity.ok(response);
        } else {
            // Error: devolver mensaje amigable
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Error de Comic Vine: " + response.getError() + " (Código: " + response.getStatus_code() + ")");
        }
    }

    @Operation(summary = "Obtener personaje por ID")
    @GetMapping("/{id}")
    public ResponseEntity<?> getCharacterById(@PathVariable String id) {
        try {
            ComicVineApiResponse response = characterService.getCharacterById(id);
            if (response.getStatus_code() != null && response.getStatus_code() == 1) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Error de Comic Vine: " + response.getError() + " (Código: " + response.getStatus_code() + ")");
            }
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("ID de personaje inválido: " + id);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al obtener el personaje: " + e.getMessage());
        }
    }
}
