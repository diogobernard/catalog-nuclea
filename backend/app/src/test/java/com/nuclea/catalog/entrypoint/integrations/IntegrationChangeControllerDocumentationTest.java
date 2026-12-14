package com.nuclea.catalog.entrypoint.integrations;

import static com.nuclea.catalog.entrypoint.integrations.IntegrationFixtures.ID;
import static com.nuclea.catalog.entrypoint.integrations.IntegrationFixtures.storedIntegration;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.delete;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.patch;
import static org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath;
import static org.springframework.restdocs.payload.PayloadDocumentation.requestFields;
import static org.springframework.restdocs.payload.PayloadDocumentation.responseFields;
import static org.springframework.restdocs.request.RequestDocumentation.parameterWithName;
import static org.springframework.restdocs.request.RequestDocumentation.pathParameters;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.nuclea.catalog.entrypoint.model.patch.JsonMergePatch;
import com.nuclea.catalog.exception.DuplicateIntegrationException;
import com.nuclea.catalog.exception.IntegrationNotFoundException;
import com.nuclea.catalog.exception.ProductInactiveException;
import com.nuclea.catalog.model.integration.IntegrationKey;
import com.nuclea.catalog.support.ProblemFields;
import com.nuclea.catalog.support.RestDocsConfiguration;
import com.nuclea.catalog.usecase.integration.DeleteIntegration;
import com.nuclea.catalog.usecase.integration.IntegrationPatch;
import com.nuclea.catalog.usecase.integration.UpdateIntegration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restdocs.test.autoconfigure.AutoConfigureRestDocs;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.restdocs.payload.JsonFieldType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@Tag("integration")
@WebMvcTest(IntegrationChangeController.class)
@AutoConfigureRestDocs
@Import(RestDocsConfiguration.class)
class IntegrationChangeControllerDocumentationTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UpdateIntegration updateIntegration;

    @MockitoBean
    private DeleteIntegration deleteIntegration;

    @BeforeEach
    void appliesThePatchToTheStoredIntegration() {
        when(updateIntegration.execute(eq(ID), any(IntegrationPatch.class)))
            .thenAnswer(call -> call.getArgument(1, IntegrationPatch.class).applyTo(storedIntegration()));
    }

    private ResultActions patchIntegration(String body) throws Exception {
        return mockMvc.perform(patch("/integrations/{id}", ID).contentType(JsonMergePatch.MEDIA_TYPE).content(body));
    }

    @Test
    void documenta_a_alteracao_so_da_descricao() throws Exception {
        patchIntegration("{ \"description\": \"Grava e consulta as transações\" }")
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.description").value("Grava e consulta as transações"))
            .andExpect(jsonPath("$.permission").value("write"))
            .andDo(document(
                "integrations/alterar-descricao",
                pathParameters(parameterWithName("id").description("Identificador da integração, em hexadecimal.")),
                requestFields(fieldWithPath("description").type(JsonFieldType.STRING)
                    .description("Novo rótulo da seta; `null` remove a descrição.")),
                responseFields(IntegrationFields.response())));
    }

    @Test
    void documenta_a_remocao_da_descricao_com_null() throws Exception {
        patchIntegration("{ \"description\": null }")
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.description").doesNotExist())
            .andExpect(jsonPath("$.mode").value("sync"));
    }

    @Test
    void documenta_a_recusa_de_id_diferente_do_caminho() throws Exception {
        patchIntegration("{ \"id\": \"6763a1f0c2b4e91a5d0f1a99\" }")
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("invalid-request"))
            .andDo(document("integrations/alterar-id-divergente", responseFields(ProblemFields.withExtensions(ProblemFields.errors()))));
    }

    @Test
    void documenta_a_recusa_de_null_em_campo_obrigatorio() throws Exception {
        patchIntegration("{ \"protocol\": null }")
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("invalid-request"))
            .andDo(document("integrations/alterar-campo-obrigatorio-nulo", responseFields(ProblemFields.withExtensions(ProblemFields.errors()))));
    }

    @Test
    void documenta_a_recusa_de_alteracao_que_repete_uma_integracao() throws Exception {
        var key = new IntegrationKey("pcr", "queue-firp-events", "db-firp-core");
        when(updateIntegration.execute(eq(ID), any(IntegrationPatch.class))).thenThrow(new DuplicateIntegrationException(key));

        patchIntegration("{ \"origin_id\": \"queue-firp-events\" }")
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("duplicate-integration"))
            .andDo(document("integrations/alterar-repetida", responseFields(ProblemFields.withExtensions())));
    }

    @Test
    void documenta_a_exclusao_da_integracao() throws Exception {
        mockMvc.perform(delete("/integrations/{id}", ID))
            .andExpect(status().isNoContent())
            .andDo(document(
                "integrations/excluir",
                pathParameters(parameterWithName("id").description("Identificador da integração, em hexadecimal."))));

        verify(deleteIntegration).execute(ID);
    }

    @Test
    void documenta_a_recusa_de_exclusao_de_integracao_inexistente() throws Exception {
        doThrow(new IntegrationNotFoundException("zzz")).when(deleteIntegration).execute("zzz");

        mockMvc.perform(delete("/integrations/{id}", "zzz"))
            .andExpect(status().isNotFound())
            .andDo(document("integrations/excluir-inexistente", responseFields(ProblemFields.withExtensions())));
    }

    @Test
    void documenta_a_recusa_de_exclusao_com_produto_desativado() throws Exception {
        doThrow(new ProductInactiveException("pcr")).when(deleteIntegration).execute(ID);

        mockMvc.perform(delete("/integrations/{id}", ID))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("product-inactive"))
            .andDo(document("integrations/excluir-produto-desativado", responseFields(ProblemFields.withExtensions())));
    }
}
