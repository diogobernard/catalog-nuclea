package com.nuclea.catalog.usecase.graph;

import static com.nuclea.catalog.support.CatalogFixtures.aProduct;
import static com.nuclea.catalog.support.CatalogFixtures.anIntegration;
import static com.nuclea.catalog.support.Fixtures.APPLICATION;
import static com.nuclea.catalog.support.Fixtures.DATABASE;
import static com.nuclea.catalog.support.Fixtures.PRODUCT;
import static com.nuclea.catalog.support.Fixtures.aDatabase;
import static com.nuclea.catalog.support.Fixtures.aSystem;
import static com.nuclea.catalog.support.Fixtures.anApplication;
import static com.nuclea.catalog.support.Fixtures.chosen;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nuclea.catalog.model.graph.ProductGraph;
import com.nuclea.catalog.model.system.SystemComponent;
import com.nuclea.catalog.support.InMemoryCatalog;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FindProductGraphUseCaseTest {
    private final InMemoryCatalog catalog = new InMemoryCatalog();
    private FindProductGraphUseCase useCase;

    @BeforeEach
    void setUp() {
        catalog.products.put(PRODUCT, aProduct());
        useCase = new FindProductGraphUseCase(
            catalog.productGateway(), catalog.systemGateway(), catalog.componentGateway(), catalog.integrationGateway());
    }

    @Test
    void monta_o_grafo_com_os_componentes_do_sistema_e_as_integracoes_do_produto() {
        catalog.components.put(APPLICATION, anApplication());
        catalog.components.put(DATABASE, aDatabase());
        catalog.systems.put(PRODUCT, aSystem(chosen(APPLICATION, "2"), new SystemComponent(DATABASE, null, List.of())));
        catalog.integrations.put("id-1", anIntegration());

        ProductGraph graph = useCase.execute(PRODUCT).orElseThrow();

        assertEquals(2, graph.nodes().size());
        assertEquals(1, graph.edges().size());
    }

    @Test
    void produto_sem_sistema_devolve_so_o_produto() {
        ProductGraph graph = useCase.execute(PRODUCT).orElseThrow();

        assertEquals(aProduct(), graph.product());
        assertTrue(graph.nodes().isEmpty());
    }

    @Test
    void produto_inexistente_devolve_vazio() {
        assertEquals(Optional.empty(), useCase.execute("outro"));
    }
}
