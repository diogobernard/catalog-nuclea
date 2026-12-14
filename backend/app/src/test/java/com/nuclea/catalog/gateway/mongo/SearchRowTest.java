package com.nuclea.catalog.gateway.mongo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nuclea.catalog.model.component.ApplicationInfo;
import com.nuclea.catalog.model.component.ComponentKind;
import com.nuclea.catalog.model.component.ExternalInfo;
import com.nuclea.catalog.model.component.Language;
import com.nuclea.catalog.model.component.ResourceInfo;
import com.nuclea.catalog.model.component.StackItem;
import com.nuclea.catalog.model.search.SearchCandidate;
import com.nuclea.catalog.model.system.SystemComponent;
import java.util.List;
import org.junit.jupiter.api.Test;

class SearchRowTest {
    private static SearchRow.Info info(List<SearchRow.Stack> stack) {
        return new SearchRow.Info(new Language("java", "8"), stack, null, null, null);
    }

    @Test
    void converte_aplicacao_com_item_fixo_e_item_variavel_e_a_escolha_do_produto() {
        var stack = List.of(new SearchRow.Stack("jboss", "8", null), new SearchRow.Stack("atlante", null, List.of("1", "2")));
        var item = new SystemItemDocument("connector-cd-plugin", "3", List.of(new ChosenVersionDocument("atlante", "2")));
        var row = new SearchRow("connector-cd-plugin", "application", "Conector", info(stack), item, "pcr", true);

        SearchCandidate candidate = row.toCandidate();

        assertEquals("pcr", candidate.product());
        assertTrue(candidate.productActive());
        assertEquals(
            new ApplicationInfo(new Language("java", "8"), List.of(
                new StackItem.FixedVersion("jboss", "8"), new StackItem.AvailableVersions("atlante", List.of("1", "2")))),
            candidate.component().info());
        assertEquals(new SystemComponent("connector-cd-plugin", "3", item.toDomain().stack()), candidate.systemItem());
    }

    @Test
    void aplicacao_sem_stack_e_componente_fora_de_sistemas_ficam_sem_produto_e_item() {
        var row = new SearchRow("atl.client.batch.01", "application", null, info(null), null, null, null);

        SearchCandidate candidate = row.toCandidate();

        assertNull(candidate.product());
        assertNull(candidate.systemItem());
        assertTrue(candidate.productActive());
        assertTrue(candidate.component().info().stack().isEmpty());
    }

    @Test
    void converte_banco_mensageria_e_elemento_externo() {
        var resource = new SearchRow.Info(null, null, "postgres", "relational", "16");
        var external = new SearchRow.Info(null, null, null, "person", null);

        var database = new SearchRow("db-firp-core", "database", null, resource, null, "pcr", false).toCandidate();
        var person = new SearchRow("cliente", "external", null, external, null, "pcr", true).toCandidate();

        assertEquals(new ResourceInfo("postgres", ComponentKind.RELATIONAL, "16"), database.component().info());
        assertEquals(new ExternalInfo(ComponentKind.PERSON), person.component().info());
        assertEquals(false, database.productActive());
    }
}
