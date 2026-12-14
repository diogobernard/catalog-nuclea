package com.nuclea.catalog.gateway.mongo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DuplicateKeyException;

class MongoGuardTest {
    private final MongoGuard guard = new MongoGuard(new MongoFailureHandler());
    private final MongoOperationContext context = MongoOperationContext.begin("products", "criar", "produto=pcr");

    @Test
    void devolve_o_resultado_da_operacao() {
        assertEquals("ok", guard.call(context, () -> "ok"));
    }

    @Test
    void executa_a_operacao_sem_resultado() {
        var executed = new AtomicBoolean();

        guard.run(context, () -> executed.set(true));

        assertEquals(true, executed.get());
    }

    @Test
    void deixa_passar_a_chave_duplicada_para_o_gateway_traduzir() {
        var duplicate = new DuplicateKeyException("duplicada");

        var thrown = assertThrows(DuplicateKeyException.class, () -> guard.call(context, () -> {
            throw duplicate;
        }));

        assertSame(duplicate, thrown);
    }

    @Test
    void traduz_a_falha_do_banco_preservando_a_causa() {
        var failure = new DataAccessResourceFailureException("sem conexão");

        var thrown = assertThrows(DatabaseFailureException.class, () -> guard.run(context, () -> {
            throw failure;
        }));

        assertSame(failure, thrown.getCause());
    }
}
