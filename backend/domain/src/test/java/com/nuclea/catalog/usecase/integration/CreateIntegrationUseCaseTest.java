package com.nuclea.catalog.usecase.integration;

import static com.nuclea.catalog.support.CatalogFixtures.QUEUE;
import static com.nuclea.catalog.support.CatalogFixtures.anInactiveProduct;
import static com.nuclea.catalog.support.CatalogFixtures.anIntegration;
import static com.nuclea.catalog.support.CatalogFixtures.anIntegrationTo;
import static com.nuclea.catalog.support.CatalogFixtures.anIntegrationWithProtocol;
import static com.nuclea.catalog.support.Fixtures.APPLICATION;
import static com.nuclea.catalog.support.Fixtures.DATABASE;
import static com.nuclea.catalog.support.Fixtures.PRODUCT;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nuclea.catalog.exception.DuplicateIntegrationException;
import com.nuclea.catalog.exception.IntegrationOutsideProductException;
import com.nuclea.catalog.exception.InvalidPermissionException;
import com.nuclea.catalog.exception.ProductInactiveException;
import com.nuclea.catalog.exception.UnknownComponentsException;
import com.nuclea.catalog.exception.UnknownDictionaryTermException;
import com.nuclea.catalog.exception.UnknownProductException;
import com.nuclea.catalog.model.integration.Integration;
import com.nuclea.catalog.model.integration.Permission;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CreateIntegrationUseCaseTest {
    private final IntegrationScenario scenario = new IntegrationScenario();
    private CreateIntegrationUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new CreateIntegrationUseCase(scenario.checks, scenario.catalog.integrationGateway());
    }

    @Test
    void grava_a_integracao_e_devolve_com_o_identificador() {
        Integration created = useCase.execute(anIntegration().withId(null));

        assertEquals(anIntegration().withId(created.id()), created);
        assertEquals(created, scenario.catalog.integrations.get(created.id()));
    }

    @Test
    void grava_o_protocolo_normalizado_e_registra_o_sinonimo_depois_da_gravacao() {
        Integration created = useCase.execute(anIntegrationWithProtocol("Jdbc"));

        assertEquals("jdbc", created.protocol());
        assertEquals(List.of("protocol:jdbc=Jdbc"), scenario.catalog.synonyms);
    }

    @Test
    void recusa_destino_fora_do_sistema_do_produto() {
        var error = assertThrows(IntegrationOutsideProductException.class,
            () -> useCase.execute(anIntegrationTo("outro", null)));

        assertEquals(List.of("outro"), error.components());
        assertTrue(scenario.catalog.integrations.isEmpty());
    }

    @Test
    void recusa_integracao_de_produto_sem_sistema() {
        scenario.catalog.systems.clear();

        assertThrows(IntegrationOutsideProductException.class, () -> useCase.execute(anIntegration()));
    }

    @Test
    void recusa_integracao_repetida_do_mesmo_produto_origem_e_destino() {
        useCase.execute(anIntegration().withId(null));

        assertThrows(DuplicateIntegrationException.class, () -> useCase.execute(anIntegration().withId(null)));

        assertEquals(1, scenario.catalog.integrations.size());
    }

    @Test
    void recusa_produto_desativado() {
        scenario.catalog.products.put(PRODUCT, anInactiveProduct());

        assertThrows(ProductInactiveException.class, () -> useCase.execute(anIntegration()));
    }

    @Test
    void recusa_produto_inexistente() {
        scenario.catalog.products.clear();

        assertThrows(UnknownProductException.class, () -> useCase.execute(anIntegration()));
    }

    @Test
    void exige_permissao_na_integracao_com_banco() {
        var withoutPermission = anIntegrationTo(DATABASE, null);

        assertThrows(InvalidPermissionException.class, () -> useCase.execute(withoutPermission));
    }

    @Test
    void recusa_permissao_em_integracao_sem_banco() {
        assertThrows(InvalidPermissionException.class, () -> useCase.execute(anIntegrationTo(QUEUE, Permission.READ)));
    }

    @Test
    void recusa_protocolo_sem_termo_no_dicionario_sem_gravar() {
        assertThrows(UnknownDictionaryTermException.class, () -> useCase.execute(anIntegrationWithProtocol("grpc")));

        assertTrue(scenario.catalog.integrations.isEmpty());
    }

    @Test
    void recusa_componente_do_sistema_ausente_do_catalogo() {
        scenario.catalog.components.remove(APPLICATION);

        assertThrows(UnknownComponentsException.class, () -> useCase.execute(anIntegration()));
    }

    @Test
    void propaga_a_falha_do_gateway_sem_gravar() {
        var failure = new IllegalStateException("Banco indisponível");
        scenario.catalog.existsFailure = failure;

        var error = assertThrows(IllegalStateException.class, () -> useCase.execute(anIntegration()));

        assertSame(failure, error);
        assertTrue(scenario.catalog.integrations.isEmpty());
    }
}
