package com.ricardododo.super_hero_marvel_api.repository;

import com.ricardododo.super_hero_marvel_api.entity.SearchHistory;
import com.ricardododo.super_hero_marvel_api.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SearchHistoryRepository extends JpaRepository<SearchHistory, Long> {
    List<SearchHistory> findByUserIdOrderBySearchDateDesc(Long userId);
    List<SearchHistory> findByUserOrderBySearchDateDesc(User user);
}

