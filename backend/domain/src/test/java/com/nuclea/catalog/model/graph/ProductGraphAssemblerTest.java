package com.nuclea.catalog.model.graph;

import static com.nuclea.catalog.support.CatalogFixtures.aProduct;
import static com.nuclea.catalog.support.CatalogFixtures.anIntegration;
import static com.nuclea.catalog.support.Fixtures.APPLICATION;
import static com.nuclea.catalog.support.Fixtures.DATABASE;
import static com.nuclea.catalog.support.Fixtures.PRODUCT;
import static com.nuclea.catalog.support.Fixtures.aDatabase;
import static com.nuclea.catalog.support.Fixtures.aPerson;
import static com.nuclea.catalog.support.Fixtures.aSystem;
import static com.nuclea.catalog.support.Fixtures.anApplication;
import static com.nuclea.catalog.support.Fixtures.chosen;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nuclea.catalog.model.component.CatalogComponent;
import com.nuclea.catalog.model.component.ComponentKind;
import com.nuclea.catalog.model.integration.IntegrationMode;
import com.nuclea.catalog.model.integration.Permission;
import com.nuclea.catalog.model.system.ProductSystem;
import com.nuclea.catalog.model.system.SystemComponent;
import java.util.List;
import org.junit.jupiter.api.Test;

class ProductGraphAssemblerTest {
    private static final SystemComponent DATABASE_ITEM = new SystemComponent(DATABASE, null, List.of());
    private static final SystemComponent PERSON_ITEM = new SystemComponent("cliente", null, List.of());

    private ProductGraph assemble(ProductSystem system, List<CatalogComponent> components) {
        return ProductGraphAssembler.assemble(aProduct(), system, components, List.of(anIntegration()));
    }

    @Test
    void nos_ordenados_por_nome_com_tipo_subtipo_e_versao_no_produto() {
        var system = aSystem(chosen(APPLICATION, "2"), DATABASE_ITEM, PERSON_ITEM);

        ProductGraph graph = assemble(system, List.of(aDatabase(), anApplication(), aPerson()));

        assertEquals(List.of("cliente", APPLICATION, DATABASE), graph.nodes().stream().map(GraphNode::name).toList());
        assertEquals(ComponentKind.PERSON, graph.nodes().get(0).kind());
        assertNull(graph.nodes().get(1).kind());
        assertEquals("3", graph.nodes().get(1).version());
        assertEquals(ComponentKind.RELATIONAL, graph.nodes().get(2).kind());
    }

    @Test
    void aplicacao_traz_linguagem_stack_fixa_e_escolha_do_produto_com_a_origem() {
        ProductGraph graph = assemble(aSystem(chosen(APPLICATION, "2")), List.of(anApplication()));

        assertEquals(List.of(
            new TechnologyVersion("java", "8", VersionSource.FIXED_IN_COMPONENT),
            new TechnologyVersion("jboss", "8", VersionSource.FIXED_IN_COMPONENT),
            new TechnologyVersion("atlante", "2", VersionSource.CHOSEN_IN_PRODUCT)),
            graph.nodes().getFirst().technologies());
    }

    @Test
    void banco_traz_a_tecnologia_e_elemento_externo_nao_traz_tecnologias() {
        ProductGraph graph = assemble(aSystem(DATABASE_ITEM, PERSON_ITEM), List.of(aDatabase(), aPerson()));

        assertTrue(graph.nodes().get(0).technologies().isEmpty());
        assertEquals(
            List.of(new TechnologyVersion("postgres", "16", VersionSource.FIXED_IN_COMPONENT)),
            graph.nodes().get(1).technologies());
    }

    @Test
    void escolha_pendente_aparece_com_versao_nula() {
        var withoutChoice = new SystemComponent(APPLICATION, "3", List.of());

        ProductGraph graph = assemble(aSystem(withoutChoice), List.of(anApplication()));

        TechnologyVersion atlante = graph.nodes().getFirst().technologies().getLast();
        assertNull(atlante.version());
        assertEquals(VersionSource.CHOSEN_IN_PRODUCT, atlante.source());
    }

    @Test
    void arestas_trazem_descricao_modo_protocolo_e_permissao() {
        ProductGraph graph = assemble(aSystem(chosen(APPLICATION, "2"), DATABASE_ITEM), List.of(anApplication(), aDatabase()));

        var edge = graph.edges().getFirst();

        assertEquals(new GraphEdge("id-1", APPLICATION, DATABASE, IntegrationMode.SYNC, "jdbc", Permission.WRITE,
            "Grava as transações"), edge);
    }

    @Test
    void produto_sem_sistema_devolve_so_o_produto() {
        ProductGraph graph = ProductGraphAssembler.assemble(
            aProduct(), new ProductSystem(PRODUCT, List.of()), List.of(), List.of());

        assertEquals(aProduct(), graph.product());
        assertTrue(graph.nodes().isEmpty());
        assertTrue(graph.edges().isEmpty());
    }

    @Test
    void ignora_componente_fora_do_sistema() {
        ProductGraph graph = assemble(aSystem(DATABASE_ITEM), List.of(aDatabase(), anApplication()));

        assertEquals(List.of(DATABASE), graph.nodes().stream().map(GraphNode::name).toList());
    }
}
