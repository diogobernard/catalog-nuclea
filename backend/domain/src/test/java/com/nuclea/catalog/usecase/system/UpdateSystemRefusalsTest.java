package com.nuclea.catalog.usecase.system;

import static com.nuclea.catalog.support.CatalogFixtures.aProduct;
import static com.nuclea.catalog.support.CatalogFixtures.anApplicationNamed;
import static com.nuclea.catalog.support.CatalogFixtures.anInactiveProduct;
import static com.nuclea.catalog.support.CatalogFixtures.anIntegration;
import static com.nuclea.catalog.support.Fixtures.APPLICATION;
import static com.nuclea.catalog.support.Fixtures.DATABASE;
import static com.nuclea.catalog.support.Fixtures.PRODUCT;
import static com.nuclea.catalog.support.Fixtures.aDatabase;
import static com.nuclea.catalog.support.Fixtures.aSystem;
import static com.nuclea.catalog.support.Fixtures.anApplication;
import static com.nuclea.catalog.support.Fixtures.anApplicationWith;
import static com.nuclea.catalog.support.Fixtures.atlante;
import static com.nuclea.catalog.support.Fixtures.chosen;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nuclea.catalog.exception.ComponentHasIntegrationsException;
import com.nuclea.catalog.exception.MissingVersionChoiceException;
import com.nuclea.catalog.exception.ProductInactiveException;
import com.nuclea.catalog.exception.ProductNotFoundException;
import com.nuclea.catalog.exception.SystemNotFoundException;
import com.nuclea.catalog.exception.UnknownComponentsException;
import com.nuclea.catalog.exception.VersionNotAvailableException;
import com.nuclea.catalog.model.component.IntegrationRef;
import com.nuclea.catalog.model.component.StackItem;
import com.nuclea.catalog.model.system.ChosenVersion;
import com.nuclea.catalog.model.system.SystemComponent;
import com.nuclea.catalog.support.InMemoryCatalog;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UpdateSystemRefusalsTest {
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
    void recusa_componente_a_mais_inexistente() {
        var unknown = new SystemComponent("queue-inexistente", null, List.of());

        assertThrows(UnknownComponentsException.class,
            () -> useCase.execute(PRODUCT, current -> aSystem(chosen(APPLICATION, "2"), DATABASE_ITEM, unknown)));

        assertTrue(catalog.systemUpdates.isEmpty());
    }

    @Test
    void recusa_componente_a_mais_sem_a_escolha_de_versao() {
        catalog.components.put("outra-app", anApplicationNamed("outra-app"));
        var added = new SystemComponent("outra-app", null, List.of());

        assertThrows(MissingVersionChoiceException.class,
            () -> useCase.execute(PRODUCT, current -> aSystem(chosen(APPLICATION, "2"), DATABASE_ITEM, added)));
    }

    @Test
    void recusa_versao_escolhida_fora_das_disponiveis() {
        var outside = new SystemComponent(APPLICATION, "3", List.of(new ChosenVersion("atlante", "4")));

        assertThrows(VersionNotAvailableException.class,
            () -> useCase.execute(PRODUCT, current -> aSystem(outside, DATABASE_ITEM)));
    }

    @Test
    void recusa_componente_a_menos_que_participa_de_integracoes_do_produto() {
        catalog.integrations.put("id-1", anIntegration());

        var error = assertThrows(ComponentHasIntegrationsException.class,
            () -> useCase.execute(PRODUCT, current -> aSystem(chosen(APPLICATION, "2"))));

        assertEquals(List.of(new IntegrationRef("id-1", PRODUCT, APPLICATION, DATABASE)), error.integrations());
        assertTrue(catalog.systemUpdates.isEmpty());
    }

    @Test
    void aceita_componente_a_menos_sem_integracoes() {
        useCase.execute(PRODUCT, current -> aSystem(chosen(APPLICATION, "2")));

        assertEquals(List.of(aSystem(chosen(APPLICATION, "2"))), catalog.systemUpdates);
    }

    @Test
    void exige_a_escolha_pendente_mesmo_sem_mudar_a_lista() {
        var spring = new StackItem.AvailableVersions("spring-boot", List.of("3", "4"));
        catalog.components.put(APPLICATION, anApplicationWith(atlante("1", "2", "3"), spring));

        var error = assertThrows(MissingVersionChoiceException.class, () -> useCase.execute(PRODUCT, current -> current));

        assertEquals("spring-boot", error.pending().getFirst().technology());
    }

    @Test
    void recusa_produto_desativado_sem_ler_o_sistema() {
        catalog.products.put(PRODUCT, anInactiveProduct());

        assertThrows(ProductInactiveException.class, () -> useCase.execute(PRODUCT, current -> current));
    }

    @Test
    void recusa_produto_inexistente() {
        assertThrows(ProductNotFoundException.class, () -> useCase.execute("outro", current -> current));
    }

    @Test
    void recusa_produto_sem_sistema() {
        catalog.systems.clear();

        assertThrows(SystemNotFoundException.class, () -> useCase.execute(PRODUCT, current -> current));
    }
}
