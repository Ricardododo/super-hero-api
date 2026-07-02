package com.ricardododo.super_hero_marvel_api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class SuperHeroMarvelApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(SuperHeroMarvelApiApplication.class, args);
	}

}
