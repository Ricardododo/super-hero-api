package com.ricardododo.super_hero_marvel_api.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(name = "full_name")
    private String fullName;

    @Column(nullable = false)
    private String role = "User";

    //Relación con favoritos
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @ToString.Exclude      // Evita el bucle infinito al hacer toString
    @EqualsAndHashCode.Exclude // Evita problemas con lazy loading
    private List<Favorite> favoriteList;

    //Relación con historial
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @ToString.Exclude      // Evita el bucle infinito al hacer toString
    @EqualsAndHashCode.Exclude // Evita problemas con lazy loading
    private List<SearchHistory> searchHistories;
}
