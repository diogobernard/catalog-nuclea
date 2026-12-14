package com.nuclea.catalog.entrypoint.systems;

import static com.nuclea.catalog.entrypoint.systems.SystemFixtures.CONNECTOR;
import static com.nuclea.catalog.entrypoint.systems.SystemFixtures.PRODUCT;
import static com.nuclea.catalog.entrypoint.systems.SystemFixtures.storedSystem;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.nuclea.catalog.model.system.PendingChoice;
import com.nuclea.catalog.support.RestDocsConfiguration;
import com.nuclea.catalog.usecase.system.CreateSystem;
import com.nuclea.catalog.usecase.system.FindSystem;
import com.nuclea.catalog.usecase.system.SystemView;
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
@WebMvcTest(SystemController.class)
@AutoConfigureRestDocs
@Import(RestDocsConfiguration.class)
class SystemControllerDocumentationTest {
    private static final String CREATE_BODY = """
        { "product": "pcr", "components": [
          { "component": "connector-cd-plugin", "version": "3", "stack": [ { "name": "atlante", "version": "2" } ] },
          { "component": "db-firp-core" } ] }
        """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CreateSystem createSystem;

    @MockitoBean
    private FindSystem findSystem;

    @Test
    void documenta_a_criacao_do_sistema_com_a_versao_escolhida_por_produto() throws Exception {
        when(createSystem.execute(any())).thenReturn(storedSystem());

        var result = mockMvc.perform(post("/systems").contentType(MediaType.APPLICATION_JSON).content(CREATE_BODY));

        result
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", "/systems/pcr"))
            .andExpect(jsonPath("$.components[0].stack[0].version").value("2"))
            .andExpect(jsonPath("$.components[1].version").doesNotExist())
            .andExpect(jsonPath("$.pending_choices").doesNotExist())
            .andDo(document(
                "systems/criar",
                requestFields(SystemFields.request()),
                responseHeaders(headerWithName("Location").description("Caminho do sistema criado, `/systems/{product}`.")),
                responseFields(SystemFields.response())));
    }

    @Test
    void documenta_a_consulta_do_sistema_com_as_escolhas_pendentes() throws Exception {
        var pending = new PendingChoice(CONNECTOR, "spring-boot", List.of("3", "4"));
        when(findSystem.execute(PRODUCT)).thenReturn(Optional.of(new SystemView(storedSystem(), List.of(pending))));

        var result = mockMvc.perform(get("/systems/{product}", PRODUCT));

        result
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.pending_choices[0].technology").value("spring-boot"))
            .andExpect(jsonPath("$.pending_choices[0].available_versions[1]").value("4"))
            .andDo(document(
                "systems/consultar",
                pathParameters(parameterWithName("product").description("Sigla do produto dono do sistema.")),
                responseFields(SystemFields.response())));
    }

    @Test
    void consulta_sem_pendencias_omite_o_campo_pending_choices() throws Exception {
        when(findSystem.execute(PRODUCT)).thenReturn(Optional.of(new SystemView(storedSystem(), List.of())));

        mockMvc.perform(get("/systems/{product}", PRODUCT))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.pending_choices").doesNotExist());
    }
}
