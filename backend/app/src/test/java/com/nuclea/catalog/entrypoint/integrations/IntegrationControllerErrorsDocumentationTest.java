package com.nuclea.catalog.entrypoint.integrations;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.post;
import static org.springframework.restdocs.payload.PayloadDocumentation.responseFields;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.nuclea.catalog.exception.DuplicateIntegrationException;
import com.nuclea.catalog.exception.IntegrationOutsideProductException;
import com.nuclea.catalog.exception.InvalidPermissionException;
import com.nuclea.catalog.exception.ProductInactiveException;
import com.nuclea.catalog.model.integration.IntegrationKey;
import com.nuclea.catalog.support.ProblemFields;
import com.nuclea.catalog.support.RestDocsConfiguration;
import com.nuclea.catalog.usecase.integration.CreateIntegration;
import com.nuclea.catalog.usecase.integration.FindIntegration;
import com.nuclea.catalog.usecase.integration.ListIntegrations;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restdocs.test.autoconfigure.AutoConfigureRestDocs;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@Tag("integration")
@WebMvcTest(IntegrationController.class)
@AutoConfigureRestDocs
@Import(RestDocsConfiguration.class)
class IntegrationControllerErrorsDocumentationTest {
    private static final String BODY = """
        { "product": "pcr", "origin_id": "connector-cd-plugin", "destination_id": "queue-firp-events",
          "mode": "async", "protocol": "amqp" }
        """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CreateIntegration createIntegration;

    @MockitoBean
    private FindIntegration findIntegration;

    @MockitoBean
    private ListIntegrations listIntegrations;

    private ResultActions create(String body) throws Exception {
        return mockMvc.perform(post("/integrations").contentType(MediaType.APPLICATION_JSON).content(body));
    }

    @Test
    void documenta_a_recusa_de_componente_fora_do_sistema_do_produto() throws Exception {
        when(createIntegration.execute(any()))
            .thenThrow(new IntegrationOutsideProductException("pcr", List.of("queue-firp-events")));

        create(BODY)
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.components[0]").value("queue-firp-events"))
            .andDo(document("integrations/criar-fora-do-produto", responseFields(ProblemFields.withExtensions(ProblemFields.components()))));
    }

    @Test
    void documenta_a_recusa_de_integracao_repetida() throws Exception {
        var key = new IntegrationKey("pcr", "connector-cd-plugin", "queue-firp-events");
        when(createIntegration.execute(any())).thenThrow(new DuplicateIntegrationException(key));

        create(BODY)
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("duplicate-integration"))
            .andDo(document("integrations/criar-repetida", responseFields(ProblemFields.withExtensions())));
    }

    @Test
    void documenta_a_recusa_de_permissao_ausente_em_integracao_com_banco() throws Exception {
        when(createIntegration.execute(any())).thenThrow(InvalidPermissionException.required());

        create(BODY)
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.code").value("invalid-permission"))
            .andDo(document("integrations/criar-permissao-ausente", responseFields(ProblemFields.withExtensions())));
    }

    @Test
    void documenta_a_recusa_de_permissao_em_integracao_sem_banco() throws Exception {
        when(createIntegration.execute(any())).thenThrow(InvalidPermissionException.notApplicable());

        create(BODY)
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.code").value("invalid-permission"))
            .andDo(document("integrations/criar-permissao-sem-banco", responseFields(ProblemFields.withExtensions())));
    }

    @Test
    void documenta_a_recusa_de_produto_desativado() throws Exception {
        when(createIntegration.execute(any())).thenThrow(new ProductInactiveException("pcr"));

        create(BODY)
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("product-inactive"))
            .andDo(document("integrations/criar-produto-desativado", responseFields(ProblemFields.withExtensions())));
    }

    @Test
    void documenta_a_recusa_de_modo_fora_do_conjunto() throws Exception {
        create(BODY.replace("\"async\"", "\"batch\""))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("invalid-request"))
            .andDo(document("integrations/criar-modo-invalido", responseFields(ProblemFields.withExtensions(ProblemFields.errors()))));
    }

    @Test
    void documenta_a_recusa_de_campo_obrigatorio_ausente() throws Exception {
        create("{ \"product\": \"pcr\" }")
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errors.length()").value(3))
            .andDo(document("integrations/criar-campos-ausentes", responseFields(ProblemFields.withExtensions(ProblemFields.errors()))));
    }
}
