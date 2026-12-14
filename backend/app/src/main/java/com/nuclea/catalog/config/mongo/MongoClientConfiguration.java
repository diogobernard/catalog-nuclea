package com.nuclea.catalog.config.mongo;

import com.mongodb.ConnectionString;
import com.nuclea.catalog.config.properties.CatalogProperties;
import com.nuclea.catalog.config.properties.MongoClientProperties;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.mongodb.autoconfigure.MongoClientSettingsBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class MongoClientConfiguration {
    private static final Logger LOGGER = LoggerFactory.getLogger(MongoClientConfiguration.class);

    @Bean
    MongoClientSettingsBuilderCustomizer mongoTimeouts(
            CatalogProperties catalog, @Value("${spring.mongodb.uri}") String uri) {
        MongoClientProperties timeouts = catalog.mongo();
        ConnectionString connection = new ConnectionString(uri);
        return builder -> {
            builder.applyToClusterSettings(cluster -> cluster.serverSelectionTimeout(
                timeouts.serverSelectionTimeout().toMillis(), TimeUnit.MILLISECONDS));
            builder.applyToSocketSettings(socket -> socket
                .connectTimeout((int) timeouts.connectTimeout().toMillis(), TimeUnit.MILLISECONDS)
                .readTimeout((int) timeouts.socketTimeout().toMillis(), TimeUnit.MILLISECONDS));
            logConfiguration(connection, timeouts);
        };
    }

    private static void logConfiguration(ConnectionString connection, MongoClientProperties timeouts) {
        LOGGER.info(
            "evento=configuracao_mongo hosts={} banco={} connectTimeout={} serverSelectionTimeout={} socketTimeout={}",
            connection.getHosts(),
            connection.getDatabase(),
            timeouts.connectTimeout(),
            timeouts.serverSelectionTimeout(),
            timeouts.socketTimeout());
    }
}
