package com.ricardododo.super_hero_marvel_api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ComicVineCharacterDto {
    private Integer id;
    private String name;
    private String real_name;
    private String deck;          // Descripción
    private String description;   // Descripción larga
    private String image;
    @JsonProperty("site_detail_url")
    private String siteDetailUrl;
    private List<Publisher> publishers;
    private LocalDateTime date_added;
    private LocalDateTime date_last_updated;
    private Integer issue_count;
    private Integer volume_count;

    @Data
    public static class Publisher {
        private String name;
        private String api_detail_url;
    }
}
