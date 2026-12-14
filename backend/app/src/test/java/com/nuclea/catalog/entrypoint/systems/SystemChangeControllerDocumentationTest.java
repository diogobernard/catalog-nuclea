package com.nuclea.catalog.entrypoint.systems;

import static com.nuclea.catalog.entrypoint.systems.SystemFixtures.DATABASE;
import static com.nuclea.catalog.entrypoint.systems.SystemFixtures.PRODUCT;
import static com.nuclea.catalog.entrypoint.systems.SystemFixtures.storedSystem;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.patch;
import static org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath;
import static org.springframework.restdocs.payload.PayloadDocumentation.requestFields;
import static org.springframework.restdocs.payload.PayloadDocumentation.responseFields;
import static org.springframework.restdocs.request.RequestDocumentation.parameterWithName;
import static org.springframework.restdocs.request.RequestDocumentation.pathParameters;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.nuclea.catalog.entrypoint.model.patch.JsonMergePatch;
import com.nuclea.catalog.exception.ComponentHasIntegrationsException;
import com.nuclea.catalog.model.component.IntegrationRef;
import com.nuclea.catalog.support.ProblemFields;
import com.nuclea.catalog.support.RestDocsConfiguration;
import com.nuclea.catalog.usecase.system.SystemPatch;
import com.nuclea.catalog.usecase.system.SystemView;
import com.nuclea.catalog.usecase.system.UpdateSystem;
import java.util.List;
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
@WebMvcTest(SystemChangeController.class)
@AutoConfigureRestDocs
@Import(RestDocsConfiguration.class)
class SystemChangeControllerDocumentationTest {
    private static final String ALL_WITH_NEW_VERSION = """
        { "components": [
          { "component": "connector-cd-plugin", "version": "4", "stack": [ { "name": "atlante", "version": "2" } ] },
          { "component": "db-firp-core" } ] }
        """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UpdateSystem updateSystem;

    @BeforeEach
    void appliesThePatchToTheStoredSystem() {
        when(updateSystem.execute(eq(PRODUCT), any(SystemPatch.class))).thenAnswer(call -> {
            var patch = call.getArgument(1, SystemPatch.class);
            return new SystemView(patch.applyTo(storedSystem()), List.of());
        });
    }

    private ResultActions patchSystem(String body) throws Exception {
        return mockMvc.perform(patch("/systems/{product}", PRODUCT).contentType(JsonMergePatch.MEDIA_TYPE).content(body));
    }

    @Test
    void documenta_a_alteracao_da_versao_de_um_componente_com_a_lista_completa() throws Exception {
        patchSystem(ALL_WITH_NEW_VERSION)
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.components[0].version").value("4"))
            .andExpect(jsonPath("$.components[1].component").value(DATABASE))
            .andDo(document(
                "systems/alterar-versao",
                pathParameters(parameterWithName("product").description("Sigla do produto dono do sistema.")),
                requestFields(SystemFields.components()),
                responseFields(SystemFields.response())));
    }

    @Test
    void documenta_a_inclusao_de_um_componente_na_lista() throws Exception {
        var body = """
            { "components": [
              { "component": "connector-cd-plugin", "version": "3", "stack": [ { "name": "atlante", "version": "2" } ] },
              { "component": "db-firp-core" }, { "component": "queue-firp-events" } ] }
            """;

        patchSystem(body)
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.components.length()").value(3))
            .andDo(document("systems/alterar-incluir-componente", requestFields(SystemFields.components()), responseFields(SystemFields.response())));
    }

    @Test
    void documenta_a_retirada_de_um_componente_da_lista() throws Exception {
        var body = "{ \"components\": [ { \"component\": \"connector-cd-plugin\", \"version\": \"3\", "
            + "\"stack\": [ { \"name\": \"atlante\", \"version\": \"2\" } ] } ] }";

        patchSystem(body)
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.components.length()").value(1))
            .andDo(document("systems/alterar-retirar-componente", requestFields(SystemFields.components()), responseFields(SystemFields.response())));
    }

    @Test
    void documenta_a_recusa_de_produto_diferente_do_caminho() throws Exception {
        patchSystem("{ \"product\": \"sgr\" }")
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("invalid-request"))
            .andDo(document("systems/alterar-produto-divergente", responseFields(ProblemFields.withExtensions(ProblemFields.errors()))));
    }

    @Test
    void recusa_componente_sem_o_nome() throws Exception {
        patchSystem("{ \"components\": [ { \"version\": \"1\" } ] }")
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.errors[0].message").exists());
    }

    @Test
    void documenta_a_recusa_de_retirar_componente_com_integracoes() throws Exception {
        var integration = new IntegrationRef("6763a1f0c2b4e91a5d0f1a20", PRODUCT, "connector-cd-plugin", DATABASE);
        when(updateSystem.execute(eq(PRODUCT), any(SystemPatch.class)))
            .thenThrow(new ComponentHasIntegrationsException(PRODUCT, DATABASE, List.of(integration)));

        patchSystem("{ \"components\": [] }")
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.integrations[0].destination_id").value(DATABASE))
            .andDo(document(
                "systems/alterar-componente-com-integracoes",
                responseFields(ProblemFields.withExtensions(
                    fieldWithPath("integrations").type(JsonFieldType.ARRAY).description("Integrações do produto que usam o componente."),
                    fieldWithPath("integrations[].id").type(JsonFieldType.STRING).description("Identificador da integração."),
                    fieldWithPath("integrations[].product").type(JsonFieldType.STRING).description("Sigla do produto da integração."),
                    fieldWithPath("integrations[].origin_id").type(JsonFieldType.STRING).description("Componente de origem."),
                    fieldWithPath("integrations[].destination_id").type(JsonFieldType.STRING).description("Componente de destino.")))));
    }
}
