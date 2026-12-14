package com.nuclea.catalog.gateway.mongo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.spi.ILoggingEvent;
import com.mongodb.MongoSocketReadTimeoutException;
import com.mongodb.MongoTimeoutException;
import com.mongodb.ServerAddress;
import com.nuclea.catalog.support.LogCapture;
import java.net.SocketTimeoutException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.QueryTimeoutException;

class MongoFailureHandlerTest {
    private static final String URI = "mongodb://usuario:<DB_PASSWORD_FICTICIA>@db.interno:27017/catalog";

    private final MongoFailureHandler handler = new MongoFailureHandler();
    private final MongoOperationContext context = MongoOperationContext.begin("systems", "criar", "product=pcr");

    @Test
    void registra_um_unico_erro_sanitizado_com_recurso_operacao_e_identificadores() {
        var failure = new DataAccessResourceFailureException("Falha ao conectar em " + URI);

        try (LogCapture logs = LogCapture.of(MongoFailureHandler.class)) {
            handler.translate(context, failure);

            assertEquals(1, logs.events().size());
            ILoggingEvent event = logs.events().getFirst();
            assertEquals(Level.ERROR, event.getLevel());
            assertTrue(event.getFormattedMessage().contains("evento=falha_banco recurso=systems operacao=criar"));
            assertTrue(event.getFormattedMessage().contains("identificadores=\"product=pcr\""));
            assertTrue(event.getFormattedMessage().contains("tipoErro=DataAccessResourceFailureException"));
            assertTrue(event.getFormattedMessage().contains("duracaoMs="));
            assertTrue(event.getFormattedMessage().contains("Falha ao conectar em [REMOVIDO]"));
            assertFalse(event.getFormattedMessage().contains("DB_PASSWORD"));
        }
    }

    @Test
    void devolve_a_excecao_de_falha_preservando_a_causa_sem_repassar_a_mensagem_do_driver() {
        var failure = new DataAccessResourceFailureException("Falha ao conectar em " + URI);

        DatabaseFailureException result = handler.translate(context, failure);

        assertSame(failure, result.getCause());
        assertEquals("O banco do catálogo não respondeu", result.getMessage());
    }

    @Test
    void classifica_como_timeout_a_selecao_de_servidor() {
        assertEquals("timeout", errorTypeOf(new MongoTimeoutException("Timed out after 5000 ms")));
    }

    @Test
    void classifica_como_timeout_a_leitura_no_socket() {
        var timeout = new MongoSocketReadTimeoutException("Read timed out", new ServerAddress(), null);

        assertEquals("timeout", errorTypeOf(timeout));
    }

    @Test
    void classifica_como_timeout_o_timeout_traduzido_pelo_spring() {
        assertEquals("timeout", errorTypeOf(new QueryTimeoutException("Query timed out")));
    }

    @Test
    void classifica_como_timeout_quando_a_causa_encadeada_e_um_timeout() {
        var failure = new DataAccessResourceFailureException("Falha", new SocketTimeoutException("Read timed out"));

        assertEquals("timeout", errorTypeOf(failure));
    }

    @Test
    void usa_o_tipo_da_excecao_quando_nao_e_timeout() {
        assertEquals("IllegalStateException", errorTypeOf(new IllegalStateException("Fechado")));
    }

    private String errorTypeOf(RuntimeException failure) {
        try (LogCapture logs = LogCapture.of(MongoFailureHandler.class)) {
            handler.translate(context, failure);
            String message = logs.messages().getFirst();
            int start = message.indexOf("tipoErro=") + "tipoErro=".length();
            return message.substring(start, message.indexOf(' ', start));
        }
    }
}
