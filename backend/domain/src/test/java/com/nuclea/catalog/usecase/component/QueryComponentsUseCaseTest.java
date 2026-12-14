package com.nuclea.catalog.usecase.component;

import static com.nuclea.catalog.support.Fixtures.DATABASE;
import static com.nuclea.catalog.support.Fixtures.aDatabase;
import static com.nuclea.catalog.support.Fixtures.anApplication;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.nuclea.catalog.exception.ComponentNotFoundException;
import com.nuclea.catalog.model.component.ComponentType;
import com.nuclea.catalog.model.component.ComponentUsages;
import com.nuclea.catalog.model.component.ProductRef;
import com.nuclea.catalog.support.FakeComponents;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class QueryComponentsUseCaseTest {
    private final FakeComponents components = FakeComponents.of(aDatabase(), anApplication());

    @Test
    void consulta_o_componente_pelo_nome() {
        var find = new FindComponentUseCase(components);

        assertEquals(Optional.of(aDatabase()), find.execute(DATABASE));
        assertEquals(Optional.empty(), find.execute("xyz"));
    }

    @Test
    void lista_todos_ou_so_os_do_tipo() {
        var list = new ListComponentsUseCase(components);

        assertEquals(List.of(anApplication(), aDatabase()), list.execute(null));
        assertEquals(List.of(aDatabase()), list.execute(ComponentType.DATABASE));
    }

    @Test
    void consulta_os_usos_de_um_componente_existente() {
        var usages = new ComponentUsages(DATABASE, List.of(new ProductRef("pcr", "PCR", true)), List.of());

        var found = new FindComponentUsagesUseCase(components, name -> usages).execute(DATABASE);

        assertEquals(usages, found);
    }

    @Test
    void recusa_usos_de_componente_inexistente() {
        var useCase = new FindComponentUsagesUseCase(components, name -> null);

        assertThrows(ComponentNotFoundException.class, () -> useCase.execute("xyz"));
    }
}
