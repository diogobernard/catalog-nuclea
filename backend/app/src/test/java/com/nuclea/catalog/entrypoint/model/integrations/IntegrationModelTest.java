package com.nuclea.catalog.entrypoint.model.integrations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.nuclea.catalog.model.integration.Integration;
import com.nuclea.catalog.model.integration.IntegrationMode;
import com.nuclea.catalog.model.integration.Permission;
import org.junit.jupiter.api.Test;

class IntegrationModelTest {
    private static final Integration WITH_PERMISSION = new Integration(
        "6763a1f0c2b4e91a5d0f1a20", "pcr", "connector-cd-plugin", "db-firp-core",
        IntegrationMode.SYNC, "jdbc", Permission.WRITE, "Grava as transações");

    @Test
    void request_converte_para_o_dominio_sem_id() {
        var request = new IntegrationRequest(
            "pcr", "connector-cd-plugin", "db-firp-core", "sync", "jdbc", "write", "Grava as transações");

        assertEquals(WITH_PERMISSION.withId(null), request.toDomain());
    }

    @Test
    void request_sem_permissao_converte_com_permissao_ausente() {
        var request = new IntegrationRequest("pcr", "a", "b", "async", "amqp", null, null);

        assertNull(request.toDomain().permission());
    }

    @Test
    void request_com_modo_invalido_e_recusado() {
        var request = new IntegrationRequest("pcr", "a", "b", "batch", "amqp", null, null);

        assertThrows(IllegalArgumentException.class, request::toDomain);
    }

    @Test
    void request_com_origem_igual_ao_destino_e_recusado() {
        var request = new IntegrationRequest("pcr", "a", "a", "sync", "https", null, null);

        assertThrows(IllegalArgumentException.class, request::toDomain);
    }

    @Test
    void response_converte_os_valores_do_contrato() {
        var response = IntegrationResponse.fromDomain(WITH_PERMISSION);

        assertEquals(
            new IntegrationResponse("6763a1f0c2b4e91a5d0f1a20", "pcr", "connector-cd-plugin", "db-firp-core",
                "sync", "jdbc", "write", "Grava as transações"),
            response);
    }

    @Test
    void response_preserva_permissao_e_descricao_ausentes() {
        var integration = new Integration("1", "pcr", "a", "b", IntegrationMode.ASYNC, "amqp", null, null);

        var response = IntegrationResponse.fromDomain(integration);

        assertNull(response.permission());
        assertNull(response.description());
        assertEquals("async", response.mode());
    }
}
