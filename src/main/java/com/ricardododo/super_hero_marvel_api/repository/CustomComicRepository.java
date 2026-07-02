package com.ricardododo.super_hero_marvel_api.repository;

import com.ricardododo.super_hero_marvel_api.entity.CustomComic;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomComicRepository extends JpaRepository<CustomComic, String> {
}
