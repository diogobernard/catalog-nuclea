package com.nuclea.catalog.e2e;

import static com.nuclea.catalog.e2e.CatalogFixtures.chosen;
import static com.nuclea.catalog.e2e.CatalogFixtures.plain;
import static com.nuclea.catalog.e2e.JsonAssertions.assertSameExcept;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.nuclea.catalog.e2e.CatalogFixtures.Link;
import java.util.List;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class IntegrationsApiTest extends E2ETest {
    private String product;
    private String connector;
    private String database;
    private String queue;

    @BeforeEach
    void registerSystem() {
        product = catalog.product(unique("pcr"));
        connector = catalog.connector(unique("connector"));
        database = catalog.database(unique("db-firp"));
        queue = catalog.queue(unique("queue-firp"));
        catalog.createdSystem(product, chosen(connector, "3", "2"), plain(database));
    }

    @Test
    void cria_a_integracao_com_location_e_a_consulta_pelo_id() {
        ApiResponse created = catalog.databaseIntegration(new Link(product, connector, database), "write");

        ApiResponse found = api.get(created.location());

        assertEquals(201, created.status());
        assertEquals("/integrations/" + created.text("/id"), created.location());
        assertEquals(created.body(), found.body());
    }

    @Test
    void recusa_destino_fora_do_sistema_do_produto() {
        ApiResponse refused = catalog.integration(new Link(product, connector, queue));

        assertEquals(422, refused.status());
        assertEquals("integration-outside-product", refused.code());
        assertEquals(List.of(queue), refused.texts("/components"));
    }

    @Test
    void recusa_a_integracao_repetida() {
        catalog.createdDatabaseIntegration(new Link(product, connector, database));

        ApiResponse repeated = catalog.databaseIntegration(new Link(product, connector, database), "read");

        assertEquals(409, repeated.status());
        assertEquals("duplicate-integration", repeated.code());
    }

    @Test
    void aceita_so_uma_entre_gravacoes_simultaneas_da_mesma_integracao() {
        Link link = new Link(product, connector, database);

        List<Integer> statuses = Concurrently.statuses(() -> catalog.databaseIntegration(link, "write"), 4);

        assertEquals(List.of(201, 409, 409, 409), statuses);
        assertEquals(1, api.get("/integrations?product=" + product).body().size());
    }

    @Test
    void integracao_com_banco_aceita_so_read_ou_write() {
        Link link = new Link(product, connector, database);

        ApiResponse missing = catalog.databaseIntegration(link, null);
        ApiResponse invalid = catalog.databaseIntegration(link, "admin");
        ApiResponse read = catalog.databaseIntegration(link, "read");

        assertEquals(422, missing.status());
        assertEquals("invalid-permission", missing.code());
        assertEquals(400, invalid.status());
        assertEquals(201, read.status());
        assertEquals("read", read.text("/permission"));
    }

    @Test
    void altera_so_a_descricao_e_preserva_os_demais_atributos() {
        String id = catalog.createdDatabaseIntegration(new Link(product, connector, database));
        ApiResponse before = api.get("/integrations/" + id);

        ApiResponse patched = api.patch("/integrations/" + id, "{\"description\": \"Grava as transações\"}");
        ApiResponse after = api.get("/integrations/" + id);

        assertEquals(200, patched.status());
        assertEquals("Grava as transações", after.text("/description"));
        assertSameExcept(before.body(), after.body(), "/description");
        assertFalse(stored.storedWellFormed("integrations", new ObjectId(id)).containsKey("id"));
    }

    @Test
    void recusa_trocar_o_destino_para_componente_fora_do_sistema() {
        String id = catalog.createdDatabaseIntegration(new Link(product, connector, database));

        ApiResponse refused = api.patch("/integrations/" + id, "{\"destination_id\": \"" + queue + "\"}");

        assertEquals(422, refused.status());
        assertEquals("integration-outside-product", refused.code());
        assertEquals(database, api.get("/integrations/" + id).text("/destination_id"));
    }

    @Test
    void exclui_a_integracao_e_recusa_id_inexistente() {
        String id = catalog.createdDatabaseIntegration(new Link(product, connector, database));

        ApiResponse deleted = api.delete("/integrations/" + id);
        ApiResponse missing = api.get("/integrations/" + id);

        assertEquals(204, deleted.status());
        assertEquals(404, missing.status());
        assertEquals("integration-not-found", missing.code());
        assertEquals("integration-not-found", api.get("/integrations/invalido").code());
    }

    @Test
    void remove_protocolo_de_integracao_com_banco() {
        var created = catalog.databaseIntegration(new Link(product, connector, database), "read");
        var changed = api.patch(created.location(), "{\"protocol\":null}");

        assertEquals(200, changed.status());
        assertFalse(api.get(created.location()).has("/protocol"));
        assertFalse(api.get("/products/" + product + "/graph").has("/edges/0/protocol"));
    }

    @Test
    void exige_protocolo_com_pessoa_mas_aceita_fila_sem_protocolo() {
        String other = catalog.product(unique("outro"));
        String person = catalog.person(unique("cliente"));
        catalog.createdSystem(other, chosen(connector, "3", "2"), plain(queue), plain(person));
        String body = """
            {"product":"%s","origin_id":"%s","destination_id":"%s","mode":"async"}
            """;

        var refused = api.post("/integrations", body.formatted(other, person, connector));
        var created = api.post("/integrations", body.formatted(other, connector, queue));

        assertEquals(422, refused.status());
        assertEquals("missing-protocol", refused.code());
        assertEquals(201, created.status());
        assertFalse(created.has("/protocol"));
    }
}
