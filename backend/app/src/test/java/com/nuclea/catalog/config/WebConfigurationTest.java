package com.nuclea.catalog.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.nuclea.catalog.config.properties.CatalogProperties;
import com.nuclea.catalog.config.properties.CorsProperties;
import com.nuclea.catalog.config.properties.MongoClientProperties;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;

class WebConfigurationTest {
    private final CatalogProperties catalog = new CatalogProperties(
        new MongoClientProperties(Duration.ofSeconds(5), Duration.ofSeconds(5), Duration.ofSeconds(10)),
        new CorsProperties(List.of("http://localhost:5173", "http://localhost:15173")));

    @Test
    void libera_as_origens_metodos_e_headers_do_contrato() {
        var registry = new ExposedCorsRegistry();

        new WebConfiguration().corsConfigurer(catalog).addCorsMappings(registry);

        CorsConfiguration cors = registry.configurations().get("/**");
        assertEquals(List.of("http://localhost:5173", "http://localhost:15173"), cors.getAllowedOrigins());
        assertEquals(List.of("GET", "POST", "PATCH", "DELETE"), cors.getAllowedMethods());
        assertEquals(List.of("Content-Type"), cors.getAllowedHeaders());
        assertEquals(List.of("Location"), cors.getExposedHeaders());
    }

    private static final class ExposedCorsRegistry extends CorsRegistry {
        Map<String, CorsConfiguration> configurations() {
            return getCorsConfigurations();
        }
    }
}
