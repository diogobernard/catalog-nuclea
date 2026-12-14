package com.nuclea.catalog.gateway.mongo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ch.qos.logback.classic.Level;
import com.nuclea.catalog.support.LogCapture;
import com.nuclea.catalog.support.MongoIntegrationTest;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = {
    "catalog.mongo.server-selection-timeout=1s",
    "catalog.mongo.socket-timeout=1s",
    "catalog.mongo.connect-timeout=1s",
})
class MongoFailureIT extends MongoIntegrationTest {
    @Autowired
    private MongoFailureHandler failures;

    @Test
    void com_o_banco_pausado_registra_erro_sanitizado_e_lanca_a_excecao_de_falha() {
        var dockerClient = MONGO.getDockerClient();
        dockerClient.pauseContainerCmd(MONGO.getContainerId()).exec();
        try (LogCapture logs = LogCapture.of(MongoFailureHandler.class)) {
            var context = MongoOperationContext.begin("components", "consultar", "componente=db-firp-core");

            var failure = assertThrows(DatabaseFailureException.class, () -> findComponent(context));

            assertInstanceOf(DataAccessException.class, failure.getCause());
            assertEquals(1, logs.events().size());
            assertEquals(Level.ERROR, logs.events().getFirst().getLevel());
            String message = logs.messages().getFirst();
            assertTrue(message.contains("evento=falha_banco recurso=components operacao=consultar"));
            assertTrue(message.contains("identificadores=\"componente=db-firp-core\""));
            assertTrue(message.contains("tipoErro=timeout"));
            assertFalse(message.contains("mongodb://"));
        } finally {
            dockerClient.unpauseContainerCmd(MONGO.getContainerId()).exec();
        }
    }

    private Document findComponent(MongoOperationContext context) {
        try {
            return mongo.findById("db-firp-core", Document.class, "components");
        } catch (DataAccessException failure) {
            throw failures.translate(context, failure);
        }
    }
}
