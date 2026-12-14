package com.nuclea.catalog.usecase.system;

import static com.nuclea.catalog.support.CatalogFixtures.aProduct;
import static com.nuclea.catalog.support.Fixtures.APPLICATION;
import static com.nuclea.catalog.support.Fixtures.PRODUCT;
import static com.nuclea.catalog.support.Fixtures.aSystem;
import static com.nuclea.catalog.support.Fixtures.anApplicationWith;
import static com.nuclea.catalog.support.Fixtures.atlante;
import static com.nuclea.catalog.support.Fixtures.chosen;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nuclea.catalog.exception.ProductNotFoundException;
import com.nuclea.catalog.model.component.StackItem;
import com.nuclea.catalog.model.system.ChosenVersion;
import com.nuclea.catalog.model.system.PendingChoice;
import com.nuclea.catalog.model.system.SystemComponent;
import com.nuclea.catalog.support.InMemoryCatalog;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FindSystemUseCaseTest {
    private final InMemoryCatalog catalog = new InMemoryCatalog();
    private FindSystemUseCase useCase;

    @BeforeEach
    void setUp() {
        catalog.products.put(PRODUCT, aProduct());
        catalog.components.put(APPLICATION, anApplicationWith(atlante("1", "2", "3")));
        useCase = new FindSystemUseCase(catalog.productGateway(), catalog.systemGateway(), catalog.componentGateway());
    }

    @Test
    void devolve_o_sistema_sem_pendencias_quando_todas_as_escolhas_existem() {
        catalog.systems.put(PRODUCT, aSystem(chosen(APPLICATION, "2")));

        SystemView view = useCase.execute(PRODUCT).orElseThrow();

        assertEquals(aSystem(chosen(APPLICATION, "2")), view.system());
        assertTrue(view.pendingChoices().isEmpty());
    }

    @Test
    void informa_a_pendencia_de_um_item_variavel_acrescentado_ao_componente() {
        var spring = new StackItem.AvailableVersions("spring-boot", List.of("3", "4"));
        catalog.components.put(APPLICATION, anApplicationWith(atlante("1", "2", "3"), spring));
        catalog.systems.put(PRODUCT, aSystem(chosen(APPLICATION, "2")));

        SystemView view = useCase.execute(PRODUCT).orElseThrow();

        assertEquals(List.of(new PendingChoice(APPLICATION, "spring-boot", List.of("3", "4"))), view.pendingChoices());
    }

    @Test
    void ignora_na_leitura_a_escolha_de_item_que_deixou_de_ser_variavel() {
        var obsolete = new SystemComponent(APPLICATION, "3", List.of(
            new ChosenVersion("atlante", "2"), new ChosenVersion("jboss", "8")));
        catalog.systems.put(PRODUCT, aSystem(obsolete));

        SystemView view = useCase.execute(PRODUCT).orElseThrow();

        assertEquals(aSystem(chosen(APPLICATION, "2")), view.system());
    }

    @Test
    void devolve_vazio_quando_o_produto_ainda_nao_tem_sistema() {
        assertEquals(Optional.empty(), useCase.execute(PRODUCT));
    }

    @Test
    void recusa_produto_inexistente() {
        assertThrows(ProductNotFoundException.class, () -> useCase.execute("outro"));
    }
}
