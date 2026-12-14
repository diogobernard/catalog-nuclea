package com.nuclea.catalog.entrypoint.systems;

import static com.nuclea.catalog.entrypoint.systems.SystemFixtures.CONNECTOR;
import static com.nuclea.catalog.entrypoint.systems.SystemFixtures.PRODUCT;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.get;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.post;
import static org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath;
import static org.springframework.restdocs.payload.PayloadDocumentation.responseFields;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.nuclea.catalog.exception.DuplicateSystemComponentException;
import com.nuclea.catalog.exception.MissingVersionChoiceException;
import com.nuclea.catalog.exception.ProductInactiveException;
import com.nuclea.catalog.exception.SystemAlreadyExistsException;
import com.nuclea.catalog.exception.UnknownComponentsException;
import com.nuclea.catalog.exception.UnknownProductException;
import com.nuclea.catalog.exception.VersionNotAvailableException;
import com.nuclea.catalog.model.system.PendingChoice;
import com.nuclea.catalog.support.ProblemFields;
import com.nuclea.catalog.support.RestDocsConfiguration;
import com.nuclea.catalog.usecase.system.CreateSystem;
import com.nuclea.catalog.usecase.system.FindSystem;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restdocs.test.autoconfigure.AutoConfigureRestDocs;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.restdocs.payload.JsonFieldType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@Tag("integration")
@WebMvcTest(SystemController.class)
@AutoConfigureRestDocs
@Import(RestDocsConfiguration.class)
class SystemControllerErrorsDocumentationTest {
    private static final String BODY = "{ \"product\": \"pcr\", \"components\": [ { \"component\": \"connector-cd-plugin\" } ] }";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CreateSystem createSystem;

    @MockitoBean
    private FindSystem findSystem;

    private ResultActions create(String body) throws Exception {
        return mockMvc.perform(post("/systems").contentType(MediaType.APPLICATION_JSON).content(body));
    }

    @Test
    void documenta_a_recusa_do_segundo_sistema_do_produto() throws Exception {
        when(createSystem.execute(any())).thenThrow(new SystemAlreadyExistsException(PRODUCT));

        create(BODY)
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("system-already-exists"))
            .andDo(document("systems/criar-segundo-sistema", responseFields(ProblemFields.withExtensions())));
    }

    @Test
    void documenta_a_recusa_de_produto_desativado() throws Exception {
        when(createSystem.execute(any())).thenThrow(new ProductInactiveException(PRODUCT));

        create(BODY)
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("product-inactive"))
            .andDo(document("systems/criar-produto-desativado", responseFields(ProblemFields.withExtensions())));
    }

    @Test
    void documenta_a_recusa_de_produto_inexistente() throws Exception {
        when(createSystem.execute(any())).thenThrow(new UnknownProductException("xyz"));

        create(BODY)
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.code").value("unknown-product"))
            .andDo(document("systems/criar-produto-inexistente", responseFields(ProblemFields.withExtensions())));
    }

    @Test
    void documenta_a_recusa_de_componente_inexistente() throws Exception {
        when(createSystem.execute(any())).thenThrow(new UnknownComponentsException(List.of("queue-firp-events")));

        create(BODY)
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.components[0]").value("queue-firp-events"))
            .andDo(document("systems/criar-componente-inexistente", responseFields(ProblemFields.withExtensions(ProblemFields.components()))));
    }

    @Test
    void documenta_a_recusa_de_componente_repetido() throws Exception {
        when(createSystem.execute(any())).thenThrow(new DuplicateSystemComponentException(List.of(CONNECTOR)));

        create(BODY)
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.code").value("duplicate-system-component"))
            .andDo(document("systems/criar-componente-repetido", responseFields(ProblemFields.withExtensions(ProblemFields.components()))));
    }

    @Test
    void documenta_a_recusa_de_versao_fora_das_disponiveis() throws Exception {
        var error = new VersionNotAvailableException(CONNECTOR, "atlante", "4", List.of("1", "2", "3"));
        when(createSystem.execute(any())).thenThrow(error);

        create(BODY)
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.available_versions[2]").value("3"))
            .andDo(document(
                "systems/criar-versao-indisponivel",
                responseFields(ProblemFields.withExtensions(
                    fieldWithPath("component").type(JsonFieldType.STRING).description("Componente com a escolha recusada."),
                    fieldWithPath("technology").type(JsonFieldType.STRING).description("Tecnologia da escolha recusada."),
                    fieldWithPath("version").type(JsonFieldType.STRING).description("Versão recusada."),
                    fieldWithPath("available_versions").type(JsonFieldType.ARRAY).description("Versões que o produto pode escolher.")))));
    }

    @Test
    void documenta_a_recusa_de_escolha_de_versao_pendente() throws Exception {
        var pending = new PendingChoice(CONNECTOR, "atlante", List.of("1", "2", "3"));
        when(createSystem.execute(any())).thenThrow(new MissingVersionChoiceException(List.of(pending)));

        create(BODY)
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.pending[0].technology").value("atlante"))
            .andDo(document(
                "systems/criar-escolha-pendente",
                responseFields(ProblemFields.withExtensions(
                    fieldWithPath("pending").type(JsonFieldType.ARRAY).description("Escolhas que faltam no sistema."),
                    fieldWithPath("pending[].component").type(JsonFieldType.STRING).description("Componente sem a escolha."),
                    fieldWithPath("pending[].technology").type(JsonFieldType.STRING).description("Tecnologia sem versão escolhida."),
                    fieldWithPath("pending[].available_versions").type(JsonFieldType.ARRAY).description("Versões disponíveis para a escolha.")))));
    }

    @Test
    void documenta_a_recusa_de_corpo_sem_a_sigla_do_produto() throws Exception {
        create("{ \"components\": [] }")
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errors[0].field").value("product"))
            .andDo(document("systems/criar-sem-produto", responseFields(ProblemFields.withExtensions(ProblemFields.errors()))));
    }

    @Test
    void documenta_a_consulta_de_produto_sem_sistema() throws Exception {
        when(findSystem.execute("sgr")).thenReturn(Optional.empty());

        mockMvc.perform(get("/systems/{product}", "sgr"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("system-not-found"))
            .andDo(document("systems/consultar-sem-sistema", responseFields(ProblemFields.withExtensions())));
    }
}
