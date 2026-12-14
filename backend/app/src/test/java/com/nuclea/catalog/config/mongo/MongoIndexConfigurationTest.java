package com.nuclea.catalog.config.mongo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import ch.qos.logback.classic.Level;
import com.nuclea.catalog.support.LogCapture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.index.IndexOperations;

@ExtendWith(MockitoExtension.class)
class MongoIndexConfigurationTest {
    @Mock
    private MongoOperations mongo;

    @Mock
    private IndexOperations indexes;

    @Test
    void interrompe_a_subida_e_registra_o_erro_sanitizado_quando_a_criacao_falha() {
        var failure = new DataAccessResourceFailureException(
            "Falha em mongodb://usuario:<DB_PASSWORD_FICTICIA>@db.interno/catalog");
        when(mongo.indexOps("components")).thenReturn(indexes);
        when(indexes.createIndex(any())).thenThrow(failure);

        try (LogCapture logs = LogCapture.of(MongoIndexConfiguration.class)) {
            var error = assertThrows(IllegalStateException.class,
                () -> new MongoIndexConfiguration().catalogIndexes(mongo).afterSingletonsInstantiated());

            assertEquals(failure, error.getCause());
            assertEquals(Level.ERROR, logs.events().getFirst().getLevel());
            String message = logs.messages().getFirst();
            assertTrue(message.startsWith("evento=falha_indices"));
            assertTrue(message.contains("[REMOVIDO]"));
            assertFalse(message.contains("DB_PASSWORD"));
            assertInstanceOf(DataAccessResourceFailureException.class, error.getCause());
        }
    }
}
