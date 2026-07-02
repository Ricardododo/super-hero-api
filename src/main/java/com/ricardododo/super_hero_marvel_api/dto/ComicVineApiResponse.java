package com.ricardododo.super_hero_marvel_api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class ComicVineApiResponse{
    private String error;
    private Integer limit;
    private Integer offset;
    private Integer number_of_page_results;
    private Integer number_of_total_results;
    private Integer status_code;
    private Object results;
}
