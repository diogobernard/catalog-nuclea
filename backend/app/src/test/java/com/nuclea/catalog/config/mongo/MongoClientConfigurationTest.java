package com.nuclea.catalog.config.mongo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mongodb.MongoClientSettings;
import com.nuclea.catalog.config.properties.CatalogProperties;
import com.nuclea.catalog.config.properties.CorsProperties;
import com.nuclea.catalog.config.properties.MongoClientProperties;
import com.nuclea.catalog.support.LogCapture;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

class MongoClientConfigurationTest {
    private static final String URI = "mongodb://usuario:<DB_PASSWORD_FICTICIA>@db.interno:27017/catalog?authSource=admin";

    private final CatalogProperties catalog = new CatalogProperties(
        new MongoClientProperties(Duration.ofSeconds(2), Duration.ofSeconds(3), Duration.ofSeconds(4)),
        new CorsProperties(List.of("http://localhost:5173")));

    @Test
    void aplica_os_timeouts_configurados_ao_cliente() {
        var builder = MongoClientSettings.builder();

        new MongoClientConfiguration().mongoTimeouts(catalog, URI).customize(builder);

        MongoClientSettings settings = builder.build();
        assertEquals(3000, settings.getClusterSettings().getServerSelectionTimeout(TimeUnit.MILLISECONDS));
        assertEquals(2000, settings.getSocketSettings().getConnectTimeout(TimeUnit.MILLISECONDS));
        assertEquals(4000, settings.getSocketSettings().getReadTimeout(TimeUnit.MILLISECONDS));
    }

    @Test
    void registra_host_banco_e_timeouts_sem_usuario_senha_ou_opcoes_da_uri() {
        try (LogCapture logs = LogCapture.of(MongoClientConfiguration.class)) {
            new MongoClientConfiguration().mongoTimeouts(catalog, URI).customize(MongoClientSettings.builder());

            String message = logs.messages().getFirst();
            assertTrue(message.startsWith("evento=configuracao_mongo hosts=[db.interno:27017] banco=catalog"));
            assertTrue(message.contains("connectTimeout=PT2S serverSelectionTimeout=PT3S socketTimeout=PT4S"));
            assertFalse(message.contains("usuario"));
            assertFalse(message.contains("DB_PASSWORD"));
            assertFalse(message.contains("authSource"));
        }
    }
}
