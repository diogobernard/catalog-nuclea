package com.nuclea.catalog.config.properties;

import java.util.List;
import org.springframework.boot.context.properties.bind.DefaultValue;

public record CorsProperties(@DefaultValue("http://localhost:5173") List<String> allowedOrigins) {
}
