package com.nuclea.catalog.usecase.integration;

import static com.nuclea.catalog.support.CatalogFixtures.aProduct;
import static com.nuclea.catalog.support.CatalogFixtures.anInactiveProduct;
import static com.nuclea.catalog.support.CatalogFixtures.anIntegration;
import static com.nuclea.catalog.support.Fixtures.PRODUCT;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nuclea.catalog.exception.IntegrationNotFoundException;
import com.nuclea.catalog.exception.ProductInactiveException;
import com.nuclea.catalog.exception.ProductNotFoundException;
import com.nuclea.catalog.support.InMemoryCatalog;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class IntegrationQueriesTest {
    private final InMemoryCatalog catalog = new InMemoryCatalog();

    @BeforeEach
    void setUp() {
        catalog.products.put(PRODUCT, aProduct());
        catalog.integrations.put("id-1", anIntegration());
    }

    @Test
    void consulta_a_integracao_pelo_identificador() {
        var useCase = new FindIntegrationUseCase(catalog.integrationGateway());

        assertEquals(Optional.of(anIntegration()), useCase.execute("id-1"));
        assertEquals(Optional.empty(), useCase.execute("outro"));
    }

    @Test
    void lista_as_integracoes_do_produto() {
        var useCase = new ListIntegrationsUseCase(catalog.productGateway(), catalog.integrationGateway());

        assertEquals(List.of(anIntegration()), useCase.execute(PRODUCT));
    }

    @Test
    void lista_vazia_para_produto_sem_integracoes() {
        catalog.integrations.clear();
        var useCase = new ListIntegrationsUseCase(catalog.productGateway(), catalog.integrationGateway());

        assertTrue(useCase.execute(PRODUCT).isEmpty());
    }

    @Test
    void recusa_listar_de_produto_inexistente() {
        var useCase = new ListIntegrationsUseCase(catalog.productGateway(), catalog.integrationGateway());

        assertThrows(ProductNotFoundException.class, () -> useCase.execute("outro"));
    }

    @Test
    void exclui_a_integracao_de_produto_ativo() {
        deleteUseCase().execute("id-1");

        assertTrue(catalog.integrations.isEmpty());
    }

    @Test
    void recusa_excluir_integracao_inexistente() {
        assertThrows(IntegrationNotFoundException.class, () -> deleteUseCase().execute("outro"));
    }

    @Test
    void recusa_excluir_integracao_de_produto_desativado() {
        catalog.products.put(PRODUCT, anInactiveProduct());

        assertThrows(ProductInactiveException.class, () -> deleteUseCase().execute("id-1"));

        assertEquals(1, catalog.integrations.size());
    }

    @Test
    void recusa_excluir_integracao_de_produto_inexistente() {
        catalog.products.clear();

        assertThrows(ProductNotFoundException.class, () -> deleteUseCase().execute("id-1"));
    }

    private DeleteIntegrationUseCase deleteUseCase() {
        return new DeleteIntegrationUseCase(
            catalog.integrationGateway(), catalog.productGateway(), catalog.integrationGateway());
    }
}
