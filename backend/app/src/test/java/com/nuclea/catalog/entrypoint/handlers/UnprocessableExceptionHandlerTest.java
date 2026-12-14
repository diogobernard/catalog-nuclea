package com.nuclea.catalog.entrypoint.handlers;

import static com.nuclea.catalog.entrypoint.handlers.ProblemAssertions.assertProblem;
import static com.nuclea.catalog.entrypoint.handlers.ProblemAssertions.request;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.nuclea.catalog.entrypoint.model.PendingChoiceResponse;
import com.nuclea.catalog.exception.DuplicateSystemComponentException;
import com.nuclea.catalog.exception.IntegrationOutsideProductException;
import com.nuclea.catalog.exception.InvalidPermissionException;
import com.nuclea.catalog.exception.MissingVersionChoiceException;
import com.nuclea.catalog.exception.UnknownComponentsException;
import com.nuclea.catalog.exception.UnknownDictionaryTermException;
import com.nuclea.catalog.exception.UnknownProductException;
import com.nuclea.catalog.exception.VersionNotAvailableException;
import com.nuclea.catalog.model.dictionary.ControlledValue;
import com.nuclea.catalog.model.dictionary.DictionaryCategory;
import com.nuclea.catalog.model.system.PendingChoice;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class UnprocessableExceptionHandlerTest {
    private final UnprocessableExceptionHandler handler = new UnprocessableExceptionHandler();

    @Test
    void produto_inexistente_vira_422() {
        assertProblem(handler.unknownProduct(new UnknownProductException("x"), request()), 422, "unknown-product");
    }

    @Test
    void componentes_inexistentes_e_repetidos_trazem_a_lista() {
        var unknown = assertProblem(
            handler.unknownComponents(new UnknownComponentsException(List.of("a", "b")), request()), 422, "unknown-components");
        var repeated = assertProblem(
            handler.duplicateComponent(new DuplicateSystemComponentException(List.of("a")), request()),
            422, "duplicate-system-component");

        assertEquals(List.of("a", "b"), unknown.getProperties().get("components"));
        assertEquals(List.of("a"), repeated.getProperties().get("components"));
    }

    @Test
    void versao_indisponivel_traz_as_versoes_disponiveis() {
        var error = new VersionNotAvailableException("connector-cd-plugin", "atlante", "4", List.of("1", "2", "3"));

        var problem = assertProblem(handler.versionNotAvailable(error, request()), 422, "version-not-available");

        assertEquals("connector-cd-plugin", problem.getProperties().get("component"));
        assertEquals("atlante", problem.getProperties().get("technology"));
        assertEquals("4", problem.getProperties().get("version"));
        assertEquals(List.of("1", "2", "3"), problem.getProperties().get("available_versions"));
    }

    @Test
    void escolha_pendente_lista_as_pendencias() {
        var error = new MissingVersionChoiceException(
            List.of(new PendingChoice("connector-cd-plugin", "atlante", List.of("1", "2", "3"))));

        var problem = assertProblem(handler.missingChoice(error, request()), 422, "missing-version-choice");

        assertEquals(List.of(new PendingChoiceResponse("connector-cd-plugin", "atlante", List.of("1", "2", "3"))),
            problem.getProperties().get("pending"));
    }

    @Test
    void integracao_fora_do_produto_lista_os_componentes() {
        var error = new IntegrationOutsideProductException("pcr", List.of("x"));

        var problem = assertProblem(handler.outsideProduct(error, request()), 422, "integration-outside-product");

        assertEquals(List.of("x"), problem.getProperties().get("components"));
    }

    @Test
    void permissao_invalida_vira_422() {
        assertProblem(handler.invalidPermission(InvalidPermissionException.required(), request()), 422, "invalid-permission");
    }

    @Test
    void termo_desconhecido_traz_campo_categorias_e_valor() {
        var value = new ControlledValue("segmentation", Set.of(DictionaryCategory.SEGMENTATION), "varejo");

        var problem = assertProblem(handler.unknownTerm(new UnknownDictionaryTermException(value), request()), 422, "unknown-term");

        assertEquals("segmentation", problem.getProperties().get("field"));
        assertEquals(List.of("segmentation"), problem.getProperties().get("categories"));
        assertEquals("varejo", problem.getProperties().get("value"));
    }
}
