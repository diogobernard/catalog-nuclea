package com.nuclea.catalog.usecase.integration;

import static com.nuclea.catalog.support.CatalogFixtures.QUEUE;
import static com.nuclea.catalog.support.CatalogFixtures.anInactiveProduct;
import static com.nuclea.catalog.support.CatalogFixtures.anIntegration;
import static com.nuclea.catalog.support.CatalogFixtures.anIntegrationTo;
import static com.nuclea.catalog.support.Fixtures.PRODUCT;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nuclea.catalog.exception.DuplicateIntegrationException;
import com.nuclea.catalog.exception.IntegrationNotFoundException;
import com.nuclea.catalog.exception.IntegrationOutsideProductException;
import com.nuclea.catalog.exception.InvalidPermissionException;
import com.nuclea.catalog.exception.ProductInactiveException;
import com.nuclea.catalog.model.integration.Integration;
import com.nuclea.catalog.model.integration.IntegrationMode;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UpdateIntegrationUseCaseTest {
    private final IntegrationScenario scenario = new IntegrationScenario();
    private UpdateIntegrationUseCase useCase;

    @BeforeEach
    void setUp() {
        scenario.catalog.integrations.put("id-1", anIntegration());
        useCase = new UpdateIntegrationUseCase(
            scenario.catalog.integrationGateway(), scenario.checks, scenario.catalog.integrationGateway());
    }

    private static Integration withDescription(Integration base, String description) {
        return new Integration(base.id(), base.product(), base.originId(), base.destinationId(), base.mode(),
            base.protocol(), base.permission(), description);
    }

    @Test
    void altera_so_a_descricao_e_grava_a_integracao_alterada() {
        Integration updated = useCase.execute("id-1", current -> withDescription(current, "Grava e consulta"));

        assertEquals("Grava e consulta", updated.description());
        assertEquals(List.of(updated), scenario.catalog.integrationUpdates);
    }

    @Test
    void repeticao_ignora_a_propria_integracao_quando_origem_e_destino_nao_mudam() {
        Integration updated = useCase.execute("id-1", current -> new Integration(current.id(), current.product(),
            current.originId(), current.destinationId(), IntegrationMode.ASYNC, "amqp", current.permission(), null));

        assertEquals(IntegrationMode.ASYNC, updated.mode());
        assertEquals(List.of(updated), scenario.catalog.integrationUpdates);
        assertTrue(scenario.catalog.synonyms.isEmpty());
    }

    @Test
    void sem_mudanca_nao_grava() {
        Integration result = useCase.execute("id-1", current -> current);

        assertEquals(anIntegration(), result);
        assertTrue(scenario.catalog.integrationUpdates.isEmpty());
    }

    @Test
    void variacao_que_normaliza_para_o_valor_gravado_nao_grava() {
        useCase.execute("id-1", current -> new Integration(current.id(), current.product(), current.originId(),
            current.destinationId(), current.mode(), "JDBC", current.permission(), current.description()));

        assertTrue(scenario.catalog.integrationUpdates.isEmpty());
        assertTrue(scenario.catalog.synonyms.isEmpty());
    }

    @Test
    void registra_o_sinonimo_do_protocolo_alterado_depois_da_gravacao() {
        Integration updated = useCase.execute("id-1", current -> new Integration(current.id(), current.product(),
            current.originId(), current.destinationId(), current.mode(), "Amqp", current.permission(), null));

        assertEquals("amqp", updated.protocol());
        assertEquals(List.of("protocol:amqp=Amqp"), scenario.catalog.synonyms);
    }

    @Test
    void recusa_remover_a_permissao_de_integracao_com_banco() {
        assertThrows(InvalidPermissionException.class, () -> useCase.execute("id-1", current -> new Integration(
            current.id(), current.product(), current.originId(), current.destinationId(), current.mode(),
            current.protocol(), null, current.description())));

        assertTrue(scenario.catalog.integrationUpdates.isEmpty());
    }

    @Test
    void recusa_trocar_o_destino_para_fora_do_sistema() {
        assertThrows(IntegrationOutsideProductException.class, () -> useCase.execute("id-1", current ->
            anIntegrationTo("fora-do-sistema", null).withId(current.id())));
    }

    @Test
    void aceita_trocar_o_destino_para_uma_ligacao_inexistente() {
        Integration updated = useCase.execute("id-1", current -> new Integration(current.id(), PRODUCT,
            current.originId(), QUEUE, current.mode(), current.protocol(), null, current.description()));

        assertEquals(QUEUE, updated.destinationId());
        assertEquals(List.of(updated), scenario.catalog.integrationUpdates);
    }

    @Test
    void recusa_trocar_o_destino_para_uma_ligacao_existente() {
        scenario.catalog.integrations.put("id-2", anIntegrationTo(QUEUE, null).withId("id-2"));

        assertThrows(DuplicateIntegrationException.class, () -> useCase.execute("id-1", current ->
            new Integration(current.id(), PRODUCT, current.originId(), QUEUE, current.mode(), current.protocol(),
                null, current.description())));
    }

    @Test
    void recusa_alteracao_de_produto_desativado() {
        scenario.catalog.products.put(PRODUCT, anInactiveProduct());

        assertThrows(ProductInactiveException.class,
            () -> useCase.execute("id-1", current -> withDescription(current, "Outra")));
    }

    @Test
    void recusa_integracao_inexistente() {
        assertThrows(IntegrationNotFoundException.class, () -> useCase.execute("nao-existe", current -> current));
    }
}
