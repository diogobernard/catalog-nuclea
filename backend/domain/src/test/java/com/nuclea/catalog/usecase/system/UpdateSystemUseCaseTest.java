package com.nuclea.catalog.usecase.system;

import static com.nuclea.catalog.support.CatalogFixtures.aProduct;
import static com.nuclea.catalog.support.Fixtures.APPLICATION;
import static com.nuclea.catalog.support.Fixtures.DATABASE;
import static com.nuclea.catalog.support.Fixtures.PRODUCT;
import static com.nuclea.catalog.support.Fixtures.aDatabase;
import static com.nuclea.catalog.support.Fixtures.aSystem;
import static com.nuclea.catalog.support.Fixtures.anApplication;
import static com.nuclea.catalog.support.Fixtures.chosen;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nuclea.catalog.model.system.ChosenVersion;
import com.nuclea.catalog.model.system.SystemComponent;
import com.nuclea.catalog.support.InMemoryCatalog;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UpdateSystemUseCaseTest {
    private static final SystemComponent DATABASE_ITEM = new SystemComponent(DATABASE, null, List.of());
    private final InMemoryCatalog catalog = new InMemoryCatalog();
    private UpdateSystemUseCase useCase;

    @BeforeEach
    void setUp() {
        catalog.products.put(PRODUCT, aProduct());
        catalog.components.put(APPLICATION, anApplication());
        catalog.components.put(DATABASE, aDatabase());
        catalog.systems.put(PRODUCT, aSystem(chosen(APPLICATION, "2"), DATABASE_ITEM));
        useCase = new UpdateSystemUseCase(
            catalog.productGateway(),
            catalog.systemGateway(),
            catalog.componentGateway(),
            catalog.integrationGateway(),
            catalog.systemGateway());
    }

    @Test
    void altera_a_versao_de_um_componente_e_preserva_as_escolhas_dele_e_os_demais_componentes() {
        var changed = new SystemComponent(APPLICATION, "4", List.of(new ChosenVersion("atlante", "2")));

        SystemView view = useCase.execute(PRODUCT, current -> aSystem(changed, DATABASE_ITEM));

        assertEquals(aSystem(changed, DATABASE_ITEM), view.system());
        assertEquals(List.of(aSystem(changed, DATABASE_ITEM)), catalog.systemUpdates);
        assertTrue(view.pendingChoices().isEmpty());
    }

    @Test
    void lista_igual_a_gravada_nao_grava() {
        SystemView view = useCase.execute(PRODUCT, current -> current);

        assertEquals(catalog.systems.get(PRODUCT), view.system());
        assertTrue(catalog.systemUpdates.isEmpty());
    }

    @Test
    void descarta_as_escolhas_obsoletas_ao_gravar() {
        var obsolete = new SystemComponent(APPLICATION, "3", List.of(
            new ChosenVersion("atlante", "2"), new ChosenVersion("jboss", "8")));

        catalog.systems.put(PRODUCT, aSystem(obsolete, DATABASE_ITEM));

        useCase.execute(PRODUCT, current -> current);

        assertEquals(List.of(aSystem(chosen(APPLICATION, "2"), DATABASE_ITEM)), catalog.systemUpdates);
    }
}
