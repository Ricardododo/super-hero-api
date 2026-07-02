package com.ricardododo.super_hero_marvel_api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "custom_comics")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomComic {

    @Id
    @Column(name = "marvel_comic_id")
    private String marvelComicId; //usar el ID de Marvel como PK

    @Column(nullable = false)
    private String title;

    //Datos propios
    private Double price;
    private Integer stock;
    @Column(name = "local_notes")
    private String localNotes;

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated = LocalDateTime.now();
}
