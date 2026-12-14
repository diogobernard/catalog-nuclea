package com.nuclea.catalog.gateway.mongo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

import com.nuclea.catalog.exception.DuplicateIntegrationException;
import com.nuclea.catalog.model.integration.Integration;
import com.nuclea.catalog.model.integration.IntegrationMode;
import com.nuclea.catalog.model.integration.Permission;
import com.nuclea.catalog.support.MongoIntegrationTest;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.query.Update;

class MongoIntegrationGatewayIT extends MongoIntegrationTest {
    @Autowired
    private MongoIntegrationGateway gateway;

    private static Integration integration(String destination, Permission permission) {
        return new Integration(null, "pcr", "connector-cd-plugin", destination, IntegrationMode.SYNC, "jdbc",
            permission, "Grava as transações");
    }

    private Document raw(String id) {
        return mongo.findOne(query(where("_id").is(new ObjectId(id))), Document.class, "integrations");
    }

    @Test
    void grava_e_consulta_a_integracao_com_o_identificador_em_hexadecimal() {
        Integration created = gateway.insert(integration("db-firp-core", Permission.WRITE));

        assertTrue(ObjectId.isValid(created.id()));
        assertEquals(Optional.of(created), gateway.findById(created.id()));
        assertTrue(gateway.exists(created.key()));
        assertFalse(raw(created.id()).containsKey("_class"));
    }

    @Test
    void identificador_invalido_ou_inexistente_nao_encontra_a_integracao() {
        assertEquals(Optional.empty(), gateway.findById("nao-e-hexadecimal"));
        assertEquals(Optional.empty(), gateway.findById(new ObjectId().toHexString()));
    }

    @Test
    void duas_insercoes_concorrentes_da_mesma_integracao_uma_e_gravada_e_a_outra_recusada() throws Exception {
        Callable<Boolean> insertion = () -> {
            try {
                gateway.insert(integration("db-firp-core", Permission.WRITE));
                return true;
            } catch (DuplicateIntegrationException refused) {
                return false;
            }
        };
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<Future<Boolean>> results = executor.invokeAll(List.of(insertion, insertion));

            assertEquals(1, results.stream().filter(this::succeeded).count());
        } finally {
            executor.shutdownNow();
        }
        assertEquals(1, mongo.count(query(where("product").is("pcr")), "integrations"));
    }

    private boolean succeeded(Future<Boolean> result) {
        try {
            return result.get();
        } catch (Exception failure) {
            throw new IllegalStateException(failure);
        }
    }

    @Test
    void lista_por_produto_e_por_componente_origem_ou_destino() {
        CatalogDocuments.integration(mongo, "pcr", "connector-cd-plugin", "db-firp-core");
        CatalogDocuments.integration(mongo, "pcr", "connector-cd-plugin", "queue-firp-events");
        CatalogDocuments.integration(mongo, "pcr", "worker", "queue-firp-events");
        CatalogDocuments.integration(mongo, "sgr", "connector-cd-plugin", "db-firp-core");

        assertEquals(3, gateway.findByProduct("pcr").size());
        assertEquals(1, gateway.findByProductAndComponent("pcr", "db-firp-core").size());
        assertEquals(
            List.of("connector-cd-plugin", "worker"),
            gateway.findByProductAndComponent("pcr", "queue-firp-events").stream().map(Integration::originId).toList());
        assertEquals(2, gateway.findByProductAndComponent("pcr", "connector-cd-plugin").size());
        assertTrue(gateway.findByProductAndComponent("pcr", "outro").isEmpty());
    }

    @Test
    void update_so_da_descricao_preserva_os_demais_campos_inclusive_os_alterados_por_outra_pessoa() {
        Integration created = gateway.insert(integration("db-firp-core", Permission.WRITE));
        mongo.updateFirst(query(where("_id").is(new ObjectId(created.id()))),
            new Update().set("note", "preservada"), "integrations");
        var changed = new Integration(created.id(), "pcr", "connector-cd-plugin", "db-firp-core", IntegrationMode.SYNC,
            "jdbc", Permission.WRITE, "Grava e consulta");

        gateway.update(created, changed);

        assertEquals(Optional.of(changed), gateway.findById(created.id()));
        assertEquals("preservada", raw(created.id()).getString("note"));
    }

    @Test
    void update_remove_a_permissao_e_a_descricao_sem_deixar_os_campos() {
        Integration created = gateway.insert(integration("db-firp-core", Permission.WRITE));
        var changed = new Integration(created.id(), "pcr", "connector-cd-plugin", "db-firp-core", IntegrationMode.SYNC,
            "jdbc", null, null);

        gateway.update(created, changed);

        assertFalse(raw(created.id()).containsKey("permission"));
        assertFalse(raw(created.id()).containsKey("description"));
    }

    @Test
    void update_sem_mudanca_nao_altera_o_documento() {
        Integration created = gateway.insert(integration("db-firp-core", Permission.WRITE));
        Document before = raw(created.id());

        gateway.update(created, created);

        assertEquals(before, raw(created.id()));
    }

    @Test
    void trocar_o_destino_para_uma_ligacao_existente_e_recusado_pelo_indice_unico() {
        Integration first = gateway.insert(integration("db-firp-core", Permission.WRITE));
        Integration second = gateway.insert(integration("queue-firp-events", null));
        var toExisting = new Integration(second.id(), "pcr", "connector-cd-plugin", "db-firp-core", IntegrationMode.SYNC,
            "jdbc", Permission.WRITE, null);

        assertThrows(DuplicateIntegrationException.class, () -> gateway.update(second, toExisting));

        assertEquals("queue-firp-events", raw(second.id()).getString("destination_id"));
        assertNotNull(first.id());
    }

    @Test
    void exclui_a_integracao() {
        Integration created = gateway.insert(integration("db-firp-core", Permission.WRITE));

        gateway.delete(created.id());

        assertEquals(Optional.empty(), gateway.findById(created.id()));
        assertFalse(gateway.exists(created.key()));
    }
}
