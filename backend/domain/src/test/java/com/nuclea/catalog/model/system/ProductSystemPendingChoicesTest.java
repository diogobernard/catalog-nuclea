package com.nuclea.catalog.model.system;

import static com.nuclea.catalog.support.Fixtures.APPLICATION;
import static com.nuclea.catalog.support.Fixtures.aSystem;
import static com.nuclea.catalog.support.Fixtures.anApplication;
import static com.nuclea.catalog.support.Fixtures.anApplicationWith;
import static com.nuclea.catalog.support.Fixtures.chosen;
import static com.nuclea.catalog.support.Fixtures.jboss;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

class ProductSystemPendingChoicesTest {
    @Test
    void calcula_pendencias_dos_itens_sem_escolha() {
        var system = aSystem(new SystemComponent(APPLICATION, null, null), chosen("fora", "1"));

        var pending = system.pendingChoices(List.of(anApplication()));

        assertEquals(List.of(new PendingChoice(APPLICATION, "atlante", List.of("1", "2", "3"))), pending);
    }

    @Test
    void sem_pendencia_quando_a_escolha_existe() {
        assertEquals(List.of(), aSystem(chosen(APPLICATION, "1")).pendingChoices(List.of(anApplication())));
    }

    @Test
    void descarta_escolhas_obsoletas_e_mantem_as_demais() {
        var item = new SystemComponent(APPLICATION, "3", List.of(new ChosenVersion("atlante", "2")));
        var system = aSystem(item, chosen("fora", "1"));

        var cleaned = system.withoutObsoleteChoices(List.of(anApplicationWith(jboss())));

        assertEquals(new SystemComponent(APPLICATION, "3", null), cleaned.components().get(0));
        assertEquals(chosen("fora", "1"), cleaned.components().get(1));
    }

    @Test
    void mantem_escolhas_de_itens_que_ainda_tem_versoes_disponiveis() {
        var system = aSystem(chosen(APPLICATION, "2"));

        assertEquals(system, system.withoutObsoleteChoices(List.of(anApplication())));
    }

    @Test
    void recusa_escolha_repetida_e_versao_em_branco() {
        var repeated = List.of(new ChosenVersion("atlante", "1"), new ChosenVersion("atlante", "2"));

        assertThrows(IllegalArgumentException.class, () -> new SystemComponent("a", null, repeated));
        assertThrows(IllegalArgumentException.class, () -> new ChosenVersion("atlante", " "));
        assertThrows(IllegalArgumentException.class, () -> new ChosenVersion("", "1"));
        assertEquals(null, new SystemComponent("a", " ", null).version());
    }
}
