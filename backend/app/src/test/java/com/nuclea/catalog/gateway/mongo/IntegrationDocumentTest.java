package com.nuclea.catalog.gateway.mongo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nuclea.catalog.model.component.IntegrationRef;
import com.nuclea.catalog.model.integration.Integration;
import com.nuclea.catalog.model.integration.IntegrationMode;
import com.nuclea.catalog.model.integration.Permission;
import java.util.Set;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;

class IntegrationDocumentTest {
    private static final String ID = "6763a1f0c2b4e91a5d0f1a20";

    private static Integration integration(
            IntegrationMode mode, String protocol, Permission permission, String description) {
        return new Integration(ID, "pcr", "connector-cd-plugin", "db-firp-core", mode, protocol, permission, description);
    }

    private static Document changes(Integration previous, Integration updated) {
        return IntegrationDocument.changes(previous, updated).getUpdateObject();
    }

    @Test
    void converte_a_integracao_de_ida_e_volta_preservando_o_identificador() {
        var original = integration(IntegrationMode.SYNC, "jdbc", Permission.WRITE, "Grava");

        IntegrationDocument document = IntegrationDocument.fromDomain(original);

        assertEquals(new ObjectId(ID), document.id());
        assertEquals(original, document.toDomain());
        assertEquals(new IntegrationRef(ID, "pcr", "connector-cd-plugin", "db-firp-core"), document.toRef());
    }

    @Test
    void integracao_nova_recebe_um_identificador_e_fica_sem_campos_nulos() {
        var created = integration(IntegrationMode.ASYNC, "amqp", null, null).withId(null);

        IntegrationDocument document = IntegrationDocument.fromDomain(created);

        assertNotNull(document.id());
        assertNull(document.permission());
        assertNull(document.toDomain().permission());
        assertNull(document.description());
    }

    @Test
    void sem_mudancas_o_update_fica_vazio() {
        var original = integration(IntegrationMode.SYNC, "jdbc", Permission.WRITE, "Grava");

        assertTrue(changes(original, original).isEmpty());
    }

    @Test
    void so_a_descricao_alterada_entra_no_set() {
        var previous = integration(IntegrationMode.SYNC, "jdbc", Permission.WRITE, "Grava");
        var updated = integration(IntegrationMode.SYNC, "jdbc", Permission.WRITE, "Grava e consulta");

        Document update = changes(previous, updated);

        assertEquals(Set.of("$set"), update.keySet());
        assertEquals("Grava e consulta", update.get("$set", Document.class).get("description"));
        assertEquals(1, update.get("$set", Document.class).size());
    }

    @Test
    void campo_removido_vai_para_o_unset() {
        var previous = integration(IntegrationMode.SYNC, "jdbc", Permission.WRITE, "Grava");
        var updated = integration(IntegrationMode.SYNC, "jdbc", null, null);

        Document update = changes(previous, updated);

        assertEquals(Set.of("permission", "description"), update.get("$unset", Document.class).keySet());
        assertEquals(Set.of("$unset"), update.keySet());
    }

    @Test
    void origem_destino_modo_e_protocolo_alterados_usam_os_nomes_do_contrato() {
        var previous = integration(IntegrationMode.SYNC, "jdbc", Permission.WRITE, null);
        var updated = new Integration(ID, "pcr", "outra-app", "outro-db", IntegrationMode.ASYNC, "amqp", Permission.READ, null);

        Document set = changes(previous, updated).get("$set", Document.class);

        assertEquals(Set.of("origin_id", "destination_id", "mode", "protocol", "permission"), set.keySet());
        assertEquals("async", set.get("mode"));
        assertEquals("read", set.get("permission"));
    }
}
