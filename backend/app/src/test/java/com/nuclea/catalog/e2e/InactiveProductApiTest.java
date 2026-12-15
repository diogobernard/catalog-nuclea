package com.nuclea.catalog.e2e;

import static com.nuclea.catalog.e2e.CatalogFixtures.chosen;
import static com.nuclea.catalog.e2e.CatalogFixtures.plain;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nuclea.catalog.e2e.CatalogFixtures.Link;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class InactiveProductApiTest extends E2ETest {
    private String product;
    private String connector;
    private String database;
    private String integration;

    @BeforeEach
    void registerAndDeactivateProduct() {
        product = catalog.product(unique("pcr"));
        connector = catalog.connector(unique("connector"));
        database = catalog.database(unique("db-firp"));
        catalog.createdSystem(product, chosen(connector, "3", "2"), plain(database));
        integration = catalog.createdDatabaseIntegration(new Link(product, connector, database));
        assertEquals(200, api.patch("/products/" + product, "{\"active\": false}").status());
    }

    @Test
    void recusa_alterar_o_sistema_e_criar_outro_com_product_inactive() {
        ApiResponse patched = api.patch("/systems/" + product, "{\"components\": []}");
        ApiResponse created = catalog.system(product);

        assertEquals(409, patched.status());
        assertEquals("product-inactive", patched.code());
        assertEquals("product-inactive", created.code());
        assertEquals(2, api.get("/systems/" + product).size("/components"));
    }

    @Test
    void recusa_criar_editar_e_excluir_integracoes_com_product_inactive() {
        ApiResponse created = catalog.databaseIntegration(new Link(product, database, connector), "read");
        ApiResponse patched = api.patch("/integrations/" + integration, "{\"description\": \"Outra\"}");
        ApiResponse deleted = api.delete("/integrations/" + integration);

        assertEquals("product-inactive", created.code());
        assertEquals("product-inactive", patched.code());
        assertEquals(409, deleted.status());
        assertEquals("product-inactive", deleted.code());
        assertEquals(200, api.get("/integrations/" + integration).status());
    }

    @Test
    void oculta_o_produto_da_busca_por_padrao_e_o_inclui_com_include_inactive() {
        ApiResponse hidden = api.get("/search?product=" + product);
        ApiResponse included = api.get("/search?product=" + product + "&include_inactive=true");

        assertFalse(hidden.has("/items"));
        assertTrue(included.body().findValuesAsString("product").contains(product));
    }

    @Test
    void mantem_o_grafo_com_o_aviso_de_produto_desativado_e_reativa_o_produto() {
        ApiResponse graph = api.get("/products/" + product + "/graph");
        ApiResponse reactivated = api.patch("/products/" + product, "{\"active\": true}");
        ApiResponse edited = api.patch("/integrations/" + integration, "{\"description\": \"Outra\"}");

        assertEquals(200, graph.status());
        assertEquals(false, graph.body().path("product").path("active").asBoolean());
        assertTrue(graph.has("/product/active"));
        assertEquals(2, graph.size("/nodes"));
        assertEquals(true, reactivated.body().path("active").asBoolean());
        assertEquals(200, edited.status());
    }
}
