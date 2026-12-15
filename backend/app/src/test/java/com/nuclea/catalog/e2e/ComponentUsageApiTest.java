package com.nuclea.catalog.e2e;

import static com.nuclea.catalog.e2e.CatalogFixtures.chosen;
import static com.nuclea.catalog.e2e.CatalogFixtures.plain;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nuclea.catalog.e2e.CatalogFixtures.Link;
import org.junit.jupiter.api.Test;

class ComponentUsageApiTest extends E2ETest {
    @Test
    void recusa_a_exclusao_de_componente_em_uso_listando_produtos_e_integracoes() {
        String product = catalog.product(unique("pcr"));
        String connector = catalog.connector(unique("connector"));
        String database = catalog.database(unique("db-firp"));
        catalog.createdSystem(product, chosen(connector, "3", "2"), plain(database));
        String integration = catalog.createdDatabaseIntegration(new Link(product, connector, database));

        ApiResponse refused = api.delete("/components/" + database);

        assertEquals(409, refused.status());
        assertEquals("component-in-use", refused.code());
        assertEquals(product, refused.text("/usages/products/0/name"));
        assertEquals(integration, refused.text("/usages/integrations/0/id"));
        assertEquals(connector, refused.text("/usages/integrations/0/origin_id"));
        assertEquals(200, api.get("/components/" + database).status());
    }

    @Test
    void exclui_o_componente_depois_de_remover_o_uso() {
        String product = catalog.product(unique("pcr"));
        String database = catalog.database(unique("db-firp"));
        catalog.createdSystem(product, plain(database));
        assertEquals(409, api.delete("/components/" + database).status());

        api.patch("/systems/" + product, "{\"components\": []}");
        ApiResponse deleted = api.delete("/components/" + database);

        assertEquals(204, deleted.status());
        assertEquals(404, api.get("/components/" + database).status());
    }

    @Test
    void consulta_os_usos_do_componente_e_recusa_o_inexistente() {
        String product = catalog.product(unique("pcr"));
        String database = catalog.database(unique("db-firp"));
        catalog.createdSystem(product, plain(database));

        ApiResponse usages = api.get("/components/" + database + "/usages");
        ApiResponse missing = api.get("/components/inexistente/usages");

        assertEquals(200, usages.status());
        assertEquals(product, usages.text("/products/0/name"));
        assertTrue(usages.has("/products/0/active"));
        assertEquals("component-not-found", missing.code());
    }
}
