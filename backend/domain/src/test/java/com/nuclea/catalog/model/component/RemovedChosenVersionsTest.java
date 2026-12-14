package com.nuclea.catalog.model.component;

import static com.nuclea.catalog.support.Fixtures.APPLICATION;
import static com.nuclea.catalog.support.Fixtures.aSystem;
import static com.nuclea.catalog.support.Fixtures.anApplicationWith;
import static com.nuclea.catalog.support.Fixtures.atlante;
import static com.nuclea.catalog.support.Fixtures.chosen;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.nuclea.catalog.model.system.ProductSystem;
import java.util.List;
import org.junit.jupiter.api.Test;

class RemovedChosenVersionsTest {
    private final CatalogComponent previous = anApplicationWith(atlante("1", "2", "3"));
    private final List<ProductSystem> systems = List.of(
        aSystem(chosen(APPLICATION, "2")),
        new ProductSystem("sgr", List.of(chosen(APPLICATION, "2"))),
        new ProductSystem("abc", List.of(chosen(APPLICATION, "3"))));

    @Test
    void lista_os_produtos_que_escolheram_a_versao_removida() {
        var updated = anApplicationWith(atlante("1", "3"));

        var removed = updated.removedChosenVersions(previous, systems);

        assertEquals(List.of(new RemovedChoice("atlante", "2", List.of("pcr", "sgr"))), removed);
    }

    @Test
    void ignora_versao_removida_que_ninguem_escolheu() {
        assertEquals(List.of(), anApplicationWith(atlante("2", "3")).removedChosenVersions(previous, systems));
    }

    @Test
    void ignora_item_removido_ou_convertido_em_versao_fixa() {
        var converted = anApplicationWith(new StackItem.FixedVersion("atlante", "2"));

        assertEquals(List.of(), converted.removedChosenVersions(previous, systems));
        assertEquals(List.of(), anApplicationWith().removedChosenVersions(previous, systems));
    }

    @Test
    void ignora_sistema_sem_o_componente() {
        var others = List.of(new ProductSystem("xyz", List.of()));

        assertEquals(List.of(), anApplicationWith(atlante("1")).removedChosenVersions(previous, others));
    }
}
