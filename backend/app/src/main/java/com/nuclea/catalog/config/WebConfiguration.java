package com.nuclea.catalog.config;

import com.nuclea.catalog.config.properties.CatalogProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration(proxyBeanMethods = false)
public class WebConfiguration {
    private static final String ALL_PATHS = "/**";

    @Bean
    WebMvcConfigurer corsConfigurer(CatalogProperties catalog) {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping(ALL_PATHS)
                    .allowedOrigins(catalog.cors().allowedOrigins().toArray(String[]::new))
                    .allowedMethods(
                        HttpMethod.GET.name(),
                        HttpMethod.POST.name(),
                        HttpMethod.PATCH.name(),
                        HttpMethod.DELETE.name())
                    .allowedHeaders(HttpHeaders.CONTENT_TYPE)
                    .exposedHeaders(HttpHeaders.LOCATION);
            }
        };
    }
}
