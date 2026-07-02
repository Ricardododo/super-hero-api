package com.ricardododo.super_hero_marvel_api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;

@Configuration
public class RestTemplateConfig {

    @Bean
    public RestTemplate restTemplate(){
        RestTemplate restTemplate = new RestTemplate();

        // Añadir un interceptor para personalizar el User-Agent
        restTemplate.setInterceptors(Collections.singletonList(
                (request, body, execution) -> {
                    request.getHeaders().set("User-Agent", "MiSuperHeroApp/1.0");
                    return execution.execute(request, body);
                }
        ));

        return restTemplate;
    }
}
