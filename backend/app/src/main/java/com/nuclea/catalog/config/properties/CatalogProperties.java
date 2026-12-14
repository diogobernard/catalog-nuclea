package com.nuclea.catalog.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("catalog")
public record CatalogProperties(
        @DefaultValue MongoClientProperties mongo,
        @DefaultValue CorsProperties cors) {
}
