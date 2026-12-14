package com.nuclea.catalog.usecase.component;

import static com.nuclea.catalog.support.Fixtures.DATABASE;
import static com.nuclea.catalog.support.Fixtures.aDatabase;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.nuclea.catalog.exception.ComponentInUseException;
import com.nuclea.catalog.exception.ComponentNotFoundException;
import com.nuclea.catalog.model.component.ComponentUsages;
import com.nuclea.catalog.model.component.IntegrationRef;
import com.nuclea.catalog.model.component.ProductRef;
import com.nuclea.catalog.support.FakeComponents;
import java.util.List;
import org.junit.jupiter.api.Test;

class DeleteComponentUseCaseTest {
    private final FakeComponents components = FakeComponents.of(aDatabase());

    @Test
    void exclui_componente_livre_uma_vez() {
        new DeleteComponentUseCase(components, name -> new ComponentUsages(name, List.of(), List.of()), components)
            .execute(DATABASE);

        assertEquals(List.of(DATABASE), components.deleted());
        assertEquals(List.of(), components.components());
    }

    @Test
    void recusa_componente_em_sistema_informando_os_produtos() {
        var usages = new ComponentUsages(DATABASE, List.of(new ProductRef("pcr", "PCR", true)), List.of());

        var erro = assertThrows(
            ComponentInUseException.class,
            () -> new DeleteComponentUseCase(components, name -> usages, components).execute(DATABASE));

        assertEquals(usages, erro.usages());
        assertEquals(List.of(), components.deleted());
    }

    @Test
    void recusa_componente_em_integracao_informando_as_integracoes() {
        var integration = new IntegrationRef("1", "pcr", "connector-cd-plugin", DATABASE);
        var usages = new ComponentUsages(DATABASE, List.of(), List.of(integration));

        var erro = assertThrows(
            ComponentInUseException.class,
            () -> new DeleteComponentUseCase(components, name -> usages, components).execute(DATABASE));

        assertEquals(List.of(integration), erro.usages().integrations());
        assertEquals(List.of(), components.deleted());
    }

    @Test
    void recusa_componente_inexistente() {
        var useCase = new DeleteComponentUseCase(components, name -> new ComponentUsages(name, List.of(), List.of()), components);

        assertThrows(ComponentNotFoundException.class, () -> useCase.execute("xyz"));
    }
}
