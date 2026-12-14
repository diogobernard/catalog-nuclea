package com.nuclea.catalog.entrypoint.handlers;

import static com.nuclea.catalog.entrypoint.handlers.ProblemAssertions.assertProblem;
import static com.nuclea.catalog.entrypoint.handlers.ProblemAssertions.request;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.nuclea.catalog.entrypoint.model.IntegrationRefResponse;
import com.nuclea.catalog.entrypoint.model.ProductRefResponse;
import com.nuclea.catalog.entrypoint.model.UsagesResponse;
import com.nuclea.catalog.exception.ChosenVersionInUseException;
import com.nuclea.catalog.exception.ComponentHasIntegrationsException;
import com.nuclea.catalog.exception.ComponentInUseException;
import com.nuclea.catalog.exception.ComponentNameInUseException;
import com.nuclea.catalog.exception.DuplicateIntegrationException;
import com.nuclea.catalog.exception.ProductInactiveException;
import com.nuclea.catalog.exception.ProductNameInUseException;
import com.nuclea.catalog.exception.SystemAlreadyExistsException;
import com.nuclea.catalog.exception.TermKeyInUseException;
import com.nuclea.catalog.model.component.ComponentUsages;
import com.nuclea.catalog.model.component.IntegrationRef;
import com.nuclea.catalog.model.component.ProductRef;
import com.nuclea.catalog.model.integration.IntegrationKey;
import java.util.List;
import org.junit.jupiter.api.Test;

class ConflictExceptionHandlerTest {
    private static final IntegrationRef LINK = new IntegrationRef("1", "pcr", "connector-cd-plugin", "db-firp-core");
    private final ConflictExceptionHandler handler = new ConflictExceptionHandler();

    @Test
    void sigla_e_nome_em_uso_viram_409() {
        assertProblem(handler.productName(new ProductNameInUseException("pcr"), request()), 409, "product-name-in-use");
        assertProblem(handler.componentName(new ComponentNameInUseException("x"), request()), 409, "component-name-in-use");
    }

    @Test
    void componente_em_uso_traz_os_usos() {
        var usages = new ComponentUsages("db-firp-core", List.of(new ProductRef("pcr", "Pagamentos", true)), List.of(LINK));
        var error = new ComponentInUseException(usages);

        var problem = assertProblem(handler.componentInUse(error, request()), 409, "component-in-use");

        var expected = new UsagesResponse(
            "db-firp-core",
            List.of(new ProductRefResponse("pcr", "Pagamentos", true)),
            List.of(new IntegrationRefResponse("1", "pcr", "connector-cd-plugin", "db-firp-core")));
        assertEquals(expected, problem.getProperties().get("usages"));
        assertEquals(error.getMessage(), problem.getDetail());
    }

    @Test
    void versao_escolhida_em_uso_traz_tecnologia_versao_e_produtos() {
        var error = new ChosenVersionInUseException("atlante", "2", List.of("pcr"));

        var problem = assertProblem(handler.chosenVersion(error, request()), 409, "chosen-version-in-use");

        assertEquals("atlante", problem.getProperties().get("technology"));
        assertEquals("2", problem.getProperties().get("version"));
        assertEquals(List.of("pcr"), problem.getProperties().get("products"));
    }

    @Test
    void segundo_sistema_vira_409() {
        assertProblem(handler.systemExists(new SystemAlreadyExistsException("pcr"), request()), 409, "system-already-exists");
    }

    @Test
    void componente_com_integracoes_lista_as_integracoes() {
        var error = new ComponentHasIntegrationsException("pcr", "db-firp-core", List.of(LINK));

        var problem = assertProblem(handler.hasIntegrations(error, request()), 409, "component-has-integrations");

        assertEquals(List.of(new IntegrationRefResponse("1", "pcr", "connector-cd-plugin", "db-firp-core")),
            problem.getProperties().get("integrations"));
    }

    @Test
    void integracao_repetida_e_produto_desativado_viram_409() {
        var key = new IntegrationKey("pcr", "a", "b");

        assertProblem(handler.duplicateIntegration(new DuplicateIntegrationException(key), request()), 409, "duplicate-integration");
        assertProblem(handler.productInactive(new ProductInactiveException("pcr"), request()), 409, "product-inactive");
    }

    @Test
    void chave_de_termo_em_uso_traz_o_termo_existente() {
        var problem = assertProblem(
            handler.termKey(new TermKeyInUseException("spring", "framework:spring"), request()), 409, "term-key-in-use");

        assertEquals("framework:spring", problem.getProperties().get("existing_id"));
    }
}
