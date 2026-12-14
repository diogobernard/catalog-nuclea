package com.nuclea.catalog.usecase.system;

import static com.nuclea.catalog.support.CatalogFixtures.aProduct;
import static com.nuclea.catalog.support.CatalogFixtures.anInactiveProduct;
import static com.nuclea.catalog.support.Fixtures.APPLICATION;
import static com.nuclea.catalog.support.Fixtures.DATABASE;
import static com.nuclea.catalog.support.Fixtures.PRODUCT;
import static com.nuclea.catalog.support.Fixtures.aDatabase;
import static com.nuclea.catalog.support.Fixtures.aSystem;
import static com.nuclea.catalog.support.Fixtures.anApplication;
import static com.nuclea.catalog.support.Fixtures.chosen;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nuclea.catalog.exception.MissingVersionChoiceException;
import com.nuclea.catalog.exception.ProductInactiveException;
import com.nuclea.catalog.exception.SystemAlreadyExistsException;
import com.nuclea.catalog.exception.UnknownComponentsException;
import com.nuclea.catalog.exception.UnknownProductException;
import com.nuclea.catalog.model.system.ChosenVersion;
import com.nuclea.catalog.model.system.ProductSystem;
import com.nuclea.catalog.model.system.SystemComponent;
import com.nuclea.catalog.support.InMemoryCatalog;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CreateSystemUseCaseTest {
    private final InMemoryCatalog catalog = new InMemoryCatalog();
    private CreateSystemUseCase useCase;

    @BeforeEach
    void setUp() {
        catalog.products.put(PRODUCT, aProduct());
        catalog.components.put(APPLICATION, anApplication());
        catalog.components.put(DATABASE, aDatabase());
        useCase = new CreateSystemUseCase(catalog.productGateway(), catalog.componentGateway(), catalog.systemGateway());
    }

    @Test
    void grava_o_sistema_sem_as_escolhas_obsoletas() {
        var obsolete = new SystemComponent(APPLICATION, "3", List.of(
            new ChosenVersion("atlante", "2"), new ChosenVersion("jboss", "8")));

        ProductSystem created = useCase.execute(aSystem(obsolete));

        assertEquals(aSystem(chosen(APPLICATION, "2")), created);
        assertEquals(created, catalog.systems.get(PRODUCT));
    }

    @Test
    void recusa_segundo_sistema_do_mesmo_produto() {
        catalog.systems.put(PRODUCT, aSystem());

        assertThrows(SystemAlreadyExistsException.class, () -> useCase.execute(aSystem(chosen(APPLICATION, "1"))));
    }

    @Test
    void recusa_produto_inexistente() {
        catalog.products.clear();

        assertThrows(UnknownProductException.class, () -> useCase.execute(aSystem()));
    }

    @Test
    void recusa_produto_desativado_sem_gravar() {
        catalog.products.put(PRODUCT, anInactiveProduct());

        assertThrows(ProductInactiveException.class, () -> useCase.execute(aSystem()));

        assertTrue(catalog.systems.isEmpty());
    }

    @Test
    void recusa_componente_inexistente_sem_gravar() {
        var unknown = new SystemComponent("queue-inexistente", null, List.of());

        var error = assertThrows(UnknownComponentsException.class, () -> useCase.execute(aSystem(unknown)));

        assertEquals(List.of("queue-inexistente"), error.components());
        assertTrue(catalog.systems.isEmpty());
    }

    @Test
    void recusa_componente_sem_a_escolha_de_versao() {
        var withoutChoice = new SystemComponent(APPLICATION, "3", List.of());

        assertThrows(MissingVersionChoiceException.class, () -> useCase.execute(aSystem(withoutChoice)));
    }
}
