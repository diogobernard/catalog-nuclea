package com.nuclea.catalog.model.component;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class ComponentUsagesTest {
    @Test
    void indica_uso_por_produto_ou_por_integracao() {
        var product = new ProductRef("pcr", "Pagamentos", true);
        var integration = new IntegrationRef("1", "pcr", "a", "b");

        assertTrue(new ComponentUsages("b", List.of(product), List.of()).isUsed());
        assertTrue(new ComponentUsages("b", List.of(), List.of(integration)).isUsed());
        assertFalse(new ComponentUsages("b", List.of(), List.of()).isUsed());
    }

    @Test
    void agrupa_mudancas_de_stack_em_listas_imutaveis() {
        var changes = new StackChanges(List.of(), List.of(), List.of());

        assertTrue(changes.added().isEmpty() && changes.removed().isEmpty() && changes.changed().isEmpty());
        assertFalse(new RemovedChoice("a", "1", List.of()).isChosen());
    }
}
