package com.nuclea.catalog.entrypoint.model.graph;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nuclea.catalog.entrypoint.model.TechnologyVersionResponse;
import com.nuclea.catalog.model.component.ComponentKind;
import com.nuclea.catalog.model.component.ComponentType;
import com.nuclea.catalog.model.graph.GraphEdge;
import com.nuclea.catalog.model.graph.GraphNode;
import com.nuclea.catalog.model.graph.ProductGraph;
import com.nuclea.catalog.model.graph.TechnologyVersion;
import com.nuclea.catalog.model.graph.VersionSource;
import com.nuclea.catalog.model.integration.IntegrationMode;
import com.nuclea.catalog.model.integration.Permission;
import com.nuclea.catalog.model.product.Product;
import java.util.List;
import org.junit.jupiter.api.Test;

class GraphResponseTest {
    private static final Product PRODUCT = new Product("pcr", "Pagamentos com Cartão", "pagamentos", "cartoes", false);

    @Test
    void converte_produto_nos_e_arestas_preservando_formas_e_nulabilidade() {
        var application = new GraphNode("connector-cd-plugin", ComponentType.APPLICATION, null, "Conector", "3",
            List.of(new TechnologyVersion("atlante", "2", VersionSource.CHOSEN_IN_PRODUCT)));
        var database = new GraphNode("db-firp-core", ComponentType.DATABASE, ComponentKind.RELATIONAL, null, null, List.of());
        var edge = new GraphEdge("1", "connector-cd-plugin", "db-firp-core", IntegrationMode.SYNC, "jdbc", Permission.WRITE, "Grava");

        var response = GraphResponse.fromDomain(new ProductGraph(PRODUCT, List.of(application, database), List.of(edge)));

        assertEquals(new GraphProductResponse("pcr", "Pagamentos com Cartão", "pagamentos", "cartoes", false), response.product());
        assertNull(response.nodes().get(0).kind());
        assertEquals(List.of(new TechnologyVersionResponse("atlante", "2", "product")), response.nodes().get(0).technologies());
        assertEquals("relational", response.nodes().get(1).kind());
        assertEquals("database", response.nodes().get(1).type());
        assertEquals(new GraphEdgeResponse("1", "connector-cd-plugin", "db-firp-core", "sync", "jdbc", "write", "Grava"), response.edges().get(0));
    }

    @Test
    void aresta_sem_permissao_converte_com_permissao_ausente() {
        var edge = new GraphEdge("1", "a", "b", IntegrationMode.ASYNC, "amqp", null, null);

        assertNull(GraphEdgeResponse.fromDomain(edge).permission());
    }

    @Test
    void produto_sem_sistema_converte_sem_nos_nem_arestas() {
        var response = GraphResponse.fromDomain(new ProductGraph(PRODUCT, List.of(), List.of()));

        assertTrue(response.nodes().isEmpty());
        assertTrue(response.edges().isEmpty());
    }
}
