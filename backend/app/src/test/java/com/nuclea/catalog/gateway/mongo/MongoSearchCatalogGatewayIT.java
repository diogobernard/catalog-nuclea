package com.nuclea.catalog.gateway.mongo;

import static com.nuclea.catalog.gateway.mongo.CatalogDocuments.application;
import static com.nuclea.catalog.gateway.mongo.CatalogDocuments.choice;
import static com.nuclea.catalog.gateway.mongo.CatalogDocuments.database;
import static com.nuclea.catalog.gateway.mongo.CatalogDocuments.fixed;
import static com.nuclea.catalog.gateway.mongo.CatalogDocuments.item;
import static com.nuclea.catalog.gateway.mongo.CatalogDocuments.product;
import static com.nuclea.catalog.gateway.mongo.CatalogDocuments.system;
import static com.nuclea.catalog.gateway.mongo.CatalogDocuments.variable;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nuclea.catalog.model.search.SearchCandidate;
import com.nuclea.catalog.model.search.SearchFilters;
import com.nuclea.catalog.support.MongoIntegrationTest;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class MongoSearchCatalogGatewayIT extends MongoIntegrationTest {
    private static final String CONNECTOR = "connector-cd-plugin";
    private static final String LEGACY = "legacy-app";
    private static final String ORPHAN = "orphan-app";

    @Autowired
    private MongoSearchCatalogGateway gateway;

    @BeforeEach
    void seed() {
        application(mongo, CONNECTOR, fixed("jboss", "8"), variable("atlante", "1", "2", "3"));
        application(mongo, LEGACY, fixed("jboss", "1"), fixed("atlante", "3"));
        application(mongo, ORPHAN, variable("atlante", "1"));
        database(mongo, "db-firp-core", "postgres", "16");
        product(mongo, "pcr", true);
        product(mongo, "sgr", true);
        product(mongo, "old", false);
        system(mongo, "pcr", item(CONNECTOR, "3", choice("atlante", "1")));
        system(mongo, "sgr", item(CONNECTOR, "3", choice("atlante", "2")), item(LEGACY, null));
        system(mongo, "old", item(CONNECTOR, "3", choice("atlante", "1")));
    }

    private List<String> find(String product, String component, String technology, String version) {
        var filters = new SearchFilters(product, component, technology, version, true);
        return gateway.findCandidates(filters).stream()
            .map(candidate -> candidate.product() + "/" + candidate.component().name())
            .sorted()
            .toList();
    }

    @Test
    void elem_match_nao_casa_o_nome_de_um_item_com_a_versao_de_outro() {
        assertEquals(List.of("old/" + CONNECTOR, "pcr/" + CONNECTOR), find(null, null, "atlante", "1"));
    }

    @Test
    void atlante_na_versao_1_traz_a_escolha_do_produto_no_item_do_sistema() {
        var filters = new SearchFilters("pcr", null, "atlante", "1", false);

        SearchCandidate candidate = gateway.findCandidates(filters).getFirst();

        assertEquals("1", candidate.systemItem().chosen("atlante").orElseThrow());
        assertTrue(candidate.productActive());
    }

    @Test
    void jboss_sem_versao_traz_os_componentes_com_jboss_fixo_em_cada_produto() {
        assertEquals(
            List.of("old/" + CONNECTOR, "pcr/" + CONNECTOR, "sgr/" + CONNECTOR, "sgr/" + LEGACY),
            find(null, null, "jboss", null));
    }

    @Test
    void jboss_na_versao_8_traz_so_o_componente_com_essa_versao_fixa() {
        assertEquals(List.of("old/" + CONNECTOR, "pcr/" + CONNECTOR, "sgr/" + CONNECTOR), find(null, null, "jboss", "8"));
        assertEquals(List.of("sgr/" + LEGACY), find(null, null, "jboss", "1"));
    }

    @Test
    void tecnologia_variavel_traz_tambem_o_componente_sem_sistema_sem_produto() {
        List<String> found = find(null, null, "atlante", null);

        assertTrue(found.contains("null/" + ORPHAN));
        assertEquals(5, found.size());
    }

    @Test
    void componente_sem_sistema_vem_sem_produto_e_sem_item() {
        var filters = new SearchFilters(null, ORPHAN, null, null, false);

        SearchCandidate candidate = gateway.findCandidates(filters).getFirst();

        assertNull(candidate.product());
        assertNull(candidate.systemItem());
        assertTrue(candidate.productActive());
    }

    @Test
    void produto_desativado_vem_marcado_e_o_filtro_de_produto_restringe() {
        var filters = new SearchFilters("old", null, "atlante", null, true);

        List<SearchCandidate> candidates = gateway.findCandidates(filters);

        assertEquals(1, candidates.size());
        assertFalse(candidates.getFirst().productActive());
    }

    @Test
    void linguagem_e_tecnologia_de_banco_com_versao_sao_candidatos() {
        assertEquals(5, find(null, null, "java", "8").size());
        assertEquals(List.of("null/db-firp-core"), find(null, null, "postgres", "16"));
        assertTrue(find(null, null, "postgres", "15").isEmpty());
    }

    @Test
    void sem_filtros_traz_todos_os_pares_e_os_componentes_sem_sistema() {
        assertEquals(6, find(null, null, null, null).size());
        assertEquals(List.of("null/db-firp-core"), find(null, "db-firp-core", null, null));
    }
}
