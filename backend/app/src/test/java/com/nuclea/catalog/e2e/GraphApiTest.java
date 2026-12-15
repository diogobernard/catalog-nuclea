package com.nuclea.catalog.e2e;

import static com.nuclea.catalog.e2e.CatalogFixtures.chosen;
import static com.nuclea.catalog.e2e.CatalogFixtures.plain;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.nuclea.catalog.e2e.CatalogFixtures.Link;
import org.junit.jupiter.api.Test;

class GraphApiTest extends E2ETest {
    @Test
    void devolve_os_nos_com_tipo_e_subtipo_e_as_arestas_com_descricao_modo_e_protocolo() {
        String product = catalog.product("pcr-" + unique("g"));
        String person = catalog.person(unique("cliente"));
        String connector = catalog.connector(unique("connector"));
        String database = catalog.database(unique("db-firp"));
        catalog.createdSystem(product, plain(person), chosen(connector, "3", "2"), plain(database));
        String id = catalog.createdDatabaseIntegration(new Link(product, connector, database));

        ApiResponse graph = api.get("/products/" + product + "/graph");

        assertEquals(200, graph.status());
        assertEquals(3, graph.size("/nodes"));
        assertEquals("external", node(graph, person, "type"));
        assertEquals("person", node(graph, person, "kind"));
        assertEquals("application", node(graph, connector, "type"));
        assertEquals("relational", node(graph, database, "kind"));
        assertEquals(id, graph.text("/edges/0/id"));
        assertEquals("Chamada", graph.text("/edges/0/description"));
        assertEquals("sync", graph.text("/edges/0/mode"));
        assertEquals("jdbc", graph.text("/edges/0/protocol"));
        assertEquals("write", graph.text("/edges/0/permission"));
    }

    @Test
    void indica_a_origem_da_versao_de_cada_tecnologia_do_no() {
        String product = catalog.product(unique("pcr"));
        String connector = catalog.connector(unique("connector"));
        catalog.createdSystem(product, chosen(connector, "3", "2"));

        ApiResponse graph = api.get("/products/" + product + "/graph");

        assertEquals("3", graph.text("/nodes/0/version"));
        assertEquals("java", graph.text("/nodes/0/technologies/0/name"));
        assertEquals("component", graph.text("/nodes/0/technologies/0/source"));
        assertEquals("atlante", graph.text("/nodes/0/technologies/2/name"));
        assertEquals("product", graph.text("/nodes/0/technologies/2/source"));
        assertEquals("2", graph.text("/nodes/0/technologies/2/version"));
    }

    @Test
    void devolve_so_o_produto_quando_ele_nao_tem_sistema() {
        String product = catalog.product(unique("sgr"));

        ApiResponse graph = api.get("/products/" + product + "/graph");

        assertEquals(200, graph.status());
        assertEquals(product, graph.text("/product/name"));
        assertFalse(graph.has("/nodes"));
        assertFalse(graph.has("/edges"));
    }

    @Test
    void recusa_o_grafo_de_produto_inexistente() {
        ApiResponse missing = api.get("/products/inexistente/graph");

        assertEquals(404, missing.status());
        assertEquals("product-not-found", missing.code());
    }

    private static String node(ApiResponse graph, String name, String field) {
        for (int index = 0; index < graph.size("/nodes"); index++) {
            if (name.equals(graph.text("/nodes/" + index + "/name"))) {
                return graph.text("/nodes/" + index + "/" + field);
            }
        }
        throw new IllegalStateException("Nó ausente do grafo: " + name);
    }
}
