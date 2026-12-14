package com.nuclea.catalog.model.system;

import static com.nuclea.catalog.support.Fixtures.APPLICATION;
import static com.nuclea.catalog.support.Fixtures.DATABASE;
import static com.nuclea.catalog.support.Fixtures.aDatabase;
import static com.nuclea.catalog.support.Fixtures.aSystem;
import static com.nuclea.catalog.support.Fixtures.anApplication;
import static com.nuclea.catalog.support.Fixtures.chosen;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.nuclea.catalog.exception.DuplicateSystemComponentException;
import com.nuclea.catalog.exception.IntegrationOutsideProductException;
import com.nuclea.catalog.exception.MissingVersionChoiceException;
import com.nuclea.catalog.exception.UnknownComponentsException;
import com.nuclea.catalog.exception.VersionNotAvailableException;
import com.nuclea.catalog.model.component.CatalogComponent;
import java.util.List;
import org.junit.jupiter.api.Test;

class ProductSystemTest {
    private final List<CatalogComponent> found = List.of(anApplication(), aDatabase());

    @Test
    void aceita_sistema_consistente() {
        var system = aSystem(chosen(APPLICATION, "2"), new SystemComponent(DATABASE, null, null));

        assertDoesNotThrow(() -> system.requireConsistentWith(found));
    }

    @Test
    void recusa_componente_inexistente_com_todos_os_itens() {
        var system = aSystem(chosen("x", "1"), chosen("y", "1"), chosen("y", "1"));

        var erro = assertThrows(UnknownComponentsException.class, () -> system.requireConsistentWith(found));

        assertEquals(List.of("x", "y"), erro.components());
    }

    @Test
    void recusa_componente_repetido() {
        var system = aSystem(chosen(APPLICATION, "1"), chosen(APPLICATION, "2"));

        var erro = assertThrows(DuplicateSystemComponentException.class, () -> system.requireConsistentWith(found));

        assertEquals(List.of(APPLICATION), erro.components());
    }

    @Test
    void recusa_versao_fora_das_disponiveis() {
        var erro = assertThrows(VersionNotAvailableException.class,
            () -> aSystem(chosen(APPLICATION, "4")).requireConsistentWith(found));

        assertEquals(List.of("1", "2", "3"), erro.availableVersions());
    }

    @Test
    void recusa_escolha_ausente_listando_as_pendencias() {
        var erro = assertThrows(MissingVersionChoiceException.class,
            () -> aSystem(new SystemComponent(APPLICATION, "3", null)).requireConsistentWith(found));

        assertEquals(List.of(new PendingChoice(APPLICATION, "atlante", List.of("1", "2", "3"))), erro.pending());
    }

    @Test
    void ignora_escolha_de_tecnologia_sem_versoes_disponiveis() {
        var item = new SystemComponent(APPLICATION, null, List.of(new ChosenVersion("atlante", "1"), new ChosenVersion("jboss", "9")));

        assertDoesNotThrow(() -> aSystem(item).requireConsistentWith(found));
    }

    @Test
    void ordena_as_violacoes_inexistente_repetido_versao_e_escolha() {
        var system = aSystem(chosen("x", "1"), chosen(APPLICATION, "9"), chosen(APPLICATION, "9"));

        assertThrows(UnknownComponentsException.class, () -> system.requireConsistentWith(found));
    }

    @Test
    void calcula_os_componentes_retirados() {
        var previous = aSystem(chosen(APPLICATION, "1"), new SystemComponent(DATABASE, null, null));

        assertEquals(List.of(DATABASE), aSystem(chosen(APPLICATION, "1")).removedComponents(previous));
        assertEquals(List.of(), previous.removedComponents(previous));
    }

    @Test
    void exige_origem_e_destino_no_sistema() {
        var system = aSystem(chosen(APPLICATION, "1"));

        assertDoesNotThrow(() -> system.requireContains(APPLICATION, APPLICATION));
        var erro = assertThrows(IntegrationOutsideProductException.class, () -> system.requireContains("x", "x"));
        assertEquals(List.of("x"), erro.components());
        assertEquals(List.of("x", "y"),
            assertThrows(IntegrationOutsideProductException.class, () -> system.requireContains("x", "y")).components());
    }

    @Test
    void consulta_componente_e_versao_escolhida() {
        var system = aSystem(chosen(APPLICATION, "2"));

        assertEquals("2", system.chosenVersion(APPLICATION, "atlante").orElseThrow());
        assertEquals(true, system.contains(APPLICATION));
        assertEquals(true, system.chosenVersion("x", "atlante").isEmpty());
        assertEquals(List.of(), new ProductSystem("pcr", null).components());
    }
}
