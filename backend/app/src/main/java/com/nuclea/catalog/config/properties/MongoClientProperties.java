package com.nuclea.catalog.config.properties;

import java.time.Duration;
import org.springframework.boot.context.properties.bind.DefaultValue;

public record MongoClientProperties(
        @DefaultValue("5s") Duration connectTimeout,
        @DefaultValue("5s") Duration serverSelectionTimeout,
        @DefaultValue("10s") Duration socketTimeout) {
}
