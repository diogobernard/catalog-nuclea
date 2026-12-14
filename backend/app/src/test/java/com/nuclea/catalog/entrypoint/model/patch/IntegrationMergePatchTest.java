package com.nuclea.catalog.entrypoint.model.patch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.nuclea.catalog.model.integration.Integration;
import com.nuclea.catalog.model.integration.IntegrationMode;
import com.nuclea.catalog.model.integration.Permission;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class IntegrationMergePatchTest {
    private static final JsonMapper MAPPER = JsonMapper.builder().build();
    private static final Integration CURRENT = new Integration(
        "6763a1f0c2b4e91a5d0f1a20", "pcr", "connector-cd-plugin", "db-firp-core",
        IntegrationMode.SYNC, "jdbc", Permission.WRITE, "Grava as transações");

    private Integration apply(String body) {
        return new IntegrationMergePatch(MAPPER, MAPPER.readTree(body)).applyTo(CURRENT);
    }

    @Test
    void altera_so_a_descricao_e_mantem_os_demais_campos() {
        var updated = apply("{\"description\":\"Grava e consulta\"}");

        assertEquals("Grava e consulta", updated.description());
        assertEquals(CURRENT.withId(CURRENT.id()).permission(), updated.permission());
        assertEquals("6763a1f0c2b4e91a5d0f1a20", updated.id());
    }

    @Test
    void null_remove_a_descricao_e_a_permissao() {
        var updated = apply("{\"description\":null,\"permission\":null}");

        assertNull(updated.description());
        assertNull(updated.permission());
    }

    @Test
    void altera_origem_destino_modo_e_protocolo() {
        var updated = apply("{\"origin_id\":\"a\",\"destination_id\":\"b\",\"mode\":\"async\",\"protocol\":\"amqp\"}");

        assertEquals("a", updated.originId());
        assertEquals("b", updated.destinationId());
        assertEquals(IntegrationMode.ASYNC, updated.mode());
        assertEquals("amqp", updated.protocol());
    }

    @Test
    void aceita_identificadores_iguais_aos_atuais() {
        assertEquals(CURRENT, apply("{\"id\":\"6763a1f0c2b4e91a5d0f1a20\",\"product\":\"pcr\"}"));
    }

    @Test
    void recusa_id_divergente() {
        assertThrows(IllegalArgumentException.class, () -> apply("{\"id\":\"outro\"}"));
    }

    @Test
    void recusa_produto_divergente() {
        assertThrows(IllegalArgumentException.class, () -> apply("{\"product\":\"sgr\"}"));
    }

    @Test
    void recusa_identificador_nulo() {
        assertThrows(IllegalArgumentException.class, () -> apply("{\"id\":null}"));
    }

    @Test
    void recusa_null_em_campo_obrigatorio() {
        assertThrows(IllegalArgumentException.class, () -> apply("{\"mode\":null}"));
        assertThrows(IllegalArgumentException.class, () -> apply("{\"protocol\":null}"));
        assertThrows(IllegalArgumentException.class, () -> apply("{\"origin_id\":null}"));
    }

    @Test
    void recusa_corpo_que_nao_e_objeto() {
        assertThrows(IllegalArgumentException.class, () -> apply("\"texto\""));
    }

    @Test
    void recusa_valores_com_tipo_incorreto() {
        assertThrows(IllegalArgumentException.class, () -> apply("{\"mode\":{\"a\":1}}"));
    }
}
