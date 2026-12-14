package com.nuclea.catalog.gateway.mongo;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nuclea.catalog.model.component.StackItem;
import java.util.List;
import org.junit.jupiter.api.Test;

class StackItemDocumentTest {
    @Test
    void item_com_versao_fixa_ou_com_versoes_disponiveis_esta_bem_formado() {
        assertTrue(new StackItemDocument("jboss", "8", null).isWellFormed());
        assertTrue(new StackItemDocument("atlante", null, List.of("1")).isWellFormed());
    }

    @Test
    void item_sem_versao_com_lista_vazia_ou_com_versao_em_branco_esta_mal_formado() {
        assertFalse(new StackItemDocument("atlante", null, List.of()).isWellFormed());
        assertFalse(new StackItemDocument("jboss", " ", null).isWellFormed());
    }

    @Test
    void versoes_disponiveis_prevalecem_sobre_a_versao_fixa() {
        var item = new StackItemDocument("atlante", "1", List.of("1", "2"));

        assertTrue(item.toDomain() instanceof StackItem.AvailableVersions);
    }
}
