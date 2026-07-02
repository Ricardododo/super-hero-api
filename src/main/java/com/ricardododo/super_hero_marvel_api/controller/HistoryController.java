package com.ricardododo.super_hero_marvel_api.controller;

import com.ricardododo.super_hero_marvel_api.entity.SearchHistory;
import com.ricardododo.super_hero_marvel_api.entity.User;
import com.ricardododo.super_hero_marvel_api.repository.SearchHistoryRepository;
import com.ricardododo.super_hero_marvel_api.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/history")
public class HistoryController {

    @Autowired
    private SearchHistoryRepository searchHistoryRepository;

    @Autowired
    private UserRepository userRepository;

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }

    @GetMapping
    public ResponseEntity<List<SearchHistory>> getUserHistory() {
        User user = getCurrentUser();
        List<SearchHistory> history = searchHistoryRepository.findByUserOrderBySearchDateDesc(user);
        return ResponseEntity.ok(history);
    }
}
