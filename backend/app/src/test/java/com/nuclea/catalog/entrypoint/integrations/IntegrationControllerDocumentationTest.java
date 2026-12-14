package com.nuclea.catalog.entrypoint.integrations;

import static com.nuclea.catalog.entrypoint.integrations.IntegrationFixtures.ID;
import static com.nuclea.catalog.entrypoint.integrations.IntegrationFixtures.PRODUCT;
import static com.nuclea.catalog.entrypoint.integrations.IntegrationFixtures.storedIntegration;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.restdocs.headers.HeaderDocumentation.headerWithName;
import static org.springframework.restdocs.headers.HeaderDocumentation.responseHeaders;
import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.get;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.post;
import static org.springframework.restdocs.payload.PayloadDocumentation.requestFields;
import static org.springframework.restdocs.payload.PayloadDocumentation.responseFields;
import static org.springframework.restdocs.request.RequestDocumentation.parameterWithName;
import static org.springframework.restdocs.request.RequestDocumentation.pathParameters;
import static org.springframework.restdocs.request.RequestDocumentation.queryParameters;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.nuclea.catalog.exception.ProductNotFoundException;
import com.nuclea.catalog.model.integration.Integration;
import com.nuclea.catalog.model.integration.IntegrationMode;
import com.nuclea.catalog.support.ProblemFields;
import com.nuclea.catalog.support.RestDocsConfiguration;
import com.nuclea.catalog.usecase.integration.CreateIntegration;
import com.nuclea.catalog.usecase.integration.FindIntegration;
import com.nuclea.catalog.usecase.integration.ListIntegrations;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restdocs.test.autoconfigure.AutoConfigureRestDocs;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@Tag("integration")
@WebMvcTest(IntegrationController.class)
@AutoConfigureRestDocs
@Import(RestDocsConfiguration.class)
class IntegrationControllerDocumentationTest {
    private static final String BODY = """
        { "product": "pcr", "origin_id": "connector-cd-plugin", "destination_id": "db-firp-core",
          "mode": "sync", "protocol": "jdbc", "permission": "write", "description": "Grava as transações" }
        """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CreateIntegration createIntegration;

    @MockitoBean
    private FindIntegration findIntegration;

    @MockitoBean
    private ListIntegrations listIntegrations;

    @Test
    void documenta_a_criacao_da_integracao_com_o_header_location() throws Exception {
        when(createIntegration.execute(any())).thenReturn(storedIntegration());

        var result = mockMvc.perform(post("/integrations").contentType(MediaType.APPLICATION_JSON).content(BODY));

        result
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", "/integrations/" + ID))
            .andExpect(jsonPath("$.id").value(ID))
            .andDo(document(
                "integrations/criar",
                requestFields(IntegrationFields.request()),
                responseHeaders(headerWithName("Location").description("Caminho da integração criada, `/integrations/{id}`.")),
                responseFields(IntegrationFields.response())));
    }

    @Test
    void documenta_a_listagem_das_integracoes_do_produto() throws Exception {
        var withoutPermission = new Integration(
            "6763a1f0c2b4e91a5d0f1a21", PRODUCT, "connector-cd-plugin", "queue-firp-events",
            IntegrationMode.ASYNC, "amqp", null, null);
        when(listIntegrations.execute(PRODUCT)).thenReturn(List.of(storedIntegration(), withoutPermission));

        var result = mockMvc.perform(get("/integrations").param("product", PRODUCT));

        result
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[1].permission").doesNotExist())
            .andExpect(jsonPath("$[1].description").doesNotExist())
            .andDo(document(
                "integrations/listar",
                queryParameters(parameterWithName("product").description("Sigla do produto; obrigatório.")),
                responseFields(IntegrationFields.responseOfEach())));
    }

    @Test
    void documenta_a_listagem_de_produto_sem_integracoes_como_lista_vazia() throws Exception {
        when(listIntegrations.execute("sgr")).thenReturn(List.of());

        mockMvc.perform(get("/integrations").param("product", "sgr"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void documenta_a_recusa_da_listagem_sem_o_produto() throws Exception {
        mockMvc.perform(get("/integrations"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("invalid-request"))
            .andExpect(jsonPath("$.errors[0].field").value("product"))
            .andDo(document("integrations/listar-sem-produto", responseFields(ProblemFields.withExtensions(ProblemFields.errors()))));
    }

    @Test
    void documenta_a_recusa_da_listagem_de_produto_inexistente() throws Exception {
        when(listIntegrations.execute("xyz")).thenThrow(new ProductNotFoundException("xyz"));

        mockMvc.perform(get("/integrations").param("product", "xyz"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("product-not-found"))
            .andDo(document("integrations/listar-produto-inexistente", responseFields(ProblemFields.withExtensions())));
    }

    @Test
    void documenta_a_consulta_da_integracao_pelo_identificador() throws Exception {
        when(findIntegration.execute(ID)).thenReturn(Optional.of(storedIntegration()));

        mockMvc.perform(get("/integrations/{id}", ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.protocol").value("jdbc"))
            .andDo(document(
                "integrations/consultar",
                pathParameters(parameterWithName("id").description("Identificador da integração, em hexadecimal.")),
                responseFields(IntegrationFields.response())));
    }

    @Test
    void documenta_a_consulta_de_integracao_inexistente() throws Exception {
        when(findIntegration.execute("zzz")).thenReturn(Optional.empty());

        mockMvc.perform(get("/integrations/{id}", "zzz"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("integration-not-found"))
            .andDo(document("integrations/consultar-inexistente", responseFields(ProblemFields.withExtensions())));
    }
}
