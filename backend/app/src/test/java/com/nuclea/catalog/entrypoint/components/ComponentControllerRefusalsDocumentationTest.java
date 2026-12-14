package com.nuclea.catalog.entrypoint.components;

import static com.nuclea.catalog.support.EntrypointFixtures.anApplication;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.delete;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.get;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.patch;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.post;
import static org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath;
import static org.springframework.restdocs.payload.PayloadDocumentation.responseFields;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.nuclea.catalog.exception.ChosenVersionInUseException;
import com.nuclea.catalog.exception.ComponentInUseException;
import com.nuclea.catalog.exception.ComponentNameInUseException;
import com.nuclea.catalog.exception.ComponentNotFoundException;
import com.nuclea.catalog.model.component.ComponentUsages;
import com.nuclea.catalog.model.component.IntegrationRef;
import com.nuclea.catalog.model.component.ProductRef;
import com.nuclea.catalog.support.ProblemDetailDescriptors;
import com.nuclea.catalog.support.ProblemExtensionDescriptors;
import com.nuclea.catalog.usecase.component.ComponentPatch;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.restdocs.payload.JsonFieldType;

class ComponentControllerRefusalsDocumentationTest extends ComponentDocumentationBase {
    private static final String NEW_DATABASE = """
        {"name":"db-firp-core","type":"database","info":{"technology":"postgres","kind":"relational","version":"16"}}""";

    @Test
    void documenta_a_consulta_de_componente_inexistente() throws Exception {
        when(findComponent.execute("db-inexistente")).thenReturn(Optional.empty());

        var result = mockMvc.perform(get("/components/{name}", "db-inexistente"));

        result
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("component-not-found"))
            .andDo(document("components/consultar-inexistente",
                responseFields(ProblemDetailDescriptors.problemDetailFields())));
    }

    @Test
    void documenta_o_nome_de_componente_em_uso() throws Exception {
        when(createComponent.execute(any())).thenThrow(new ComponentNameInUseException("db-firp-core"));

        var result = mockMvc.perform(post("/components").contentType(MediaType.APPLICATION_JSON).content(NEW_DATABASE));

        result
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("component-name-in-use"))
            .andDo(document("components/criar-nome-em-uso",
                responseFields(ProblemDetailDescriptors.problemDetailFields())));
    }

    @Test
    void documenta_a_criacao_de_item_de_stack_com_as_duas_formas() throws Exception {
        String body = """
            {"name":"connector-cd-plugin","type":"application","info":{"language":{"name":"java","version":"8"},
             "stack":[{"name":"atlante","version":"1","available_versions":["1","2"]}]}}""";

        var result = mockMvc.perform(post("/components").contentType(MediaType.APPLICATION_JSON).content(body));

        result
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("invalid-request"))
            .andDo(document("components/criar-stack-invalida", responseFields(ProblemExtensionDescriptors.invalidRequest())));
    }

    @Test
    void documenta_a_exclusao_de_componente_em_uso() throws Exception {
        var usages = new ComponentUsages(
            "db-firp-core",
            List.of(new ProductRef("pcr", "Pagamentos com Cartão", true)),
            List.of(new IntegrationRef("6763a1f0c2b4e91a5d0f1a20", "pcr", "connector-cd-plugin", "db-firp-core")));
        doThrow(new ComponentInUseException(usages)).when(deleteComponent).execute("db-firp-core");

        var result = mockMvc.perform(delete("/components/{name}", "db-firp-core"));

        result
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("component-in-use"))
            .andExpect(jsonPath("$.usages.products[0].name").value("pcr"))
            .andDo(document("components/excluir-em-uso", responseFields(ProblemExtensionDescriptors.componentInUse())));
    }

    @Test
    void documenta_a_remocao_de_versao_escolhida_por_produtos() throws Exception {
        when(updateComponent.execute(eq("connector-cd-plugin"), any(ComponentPatch.class)))
            .thenThrow(new ChosenVersionInUseException("atlante", "1", List.of("pcr", "sgr")));
        String body = "{\"info\":{\"stack\":[{\"name\":\"atlante\",\"available_versions\":[\"2\",\"3\"]}]}}";

        var result = mockMvc.perform(patch("/components/{name}", "connector-cd-plugin").contentType(MERGE_PATCH).content(body));

        result
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("chosen-version-in-use"))
            .andDo(document("components/alterar-versao-escolhida-em-uso", responseFields(ProblemExtensionDescriptors.with(
                fieldWithPath("technology").type(JsonFieldType.STRING).description("Tecnologia cuja versão seria removida."),
                fieldWithPath("version").type(JsonFieldType.STRING).description("Versão removida, escolhida por produtos."),
                fieldWithPath("products").type(JsonFieldType.ARRAY).description("Siglas dos produtos que a escolheram.")))));
    }

    @Test
    void documenta_a_alteracao_que_mistura_campos_de_outro_tipo() throws Exception {
        when(updateComponent.execute(eq("connector-cd-plugin"), any(ComponentPatch.class)))
            .thenAnswer(call -> call.<ComponentPatch>getArgument(1).applyTo(anApplication()));
        String body = "{\"info\":{\"technology\":\"postgres\"}}";

        var result = mockMvc.perform(patch("/components/{name}", "connector-cd-plugin").contentType(MERGE_PATCH).content(body));

        result
            .andExpect(status().isBadRequest())
            .andDo(document("components/alterar-info-misturado", responseFields(ProblemExtensionDescriptors.invalidRequest())));
    }

    @Test
    void documenta_a_exclusao_de_componente_inexistente() throws Exception {
        doThrow(new ComponentNotFoundException("db-inexistente")).when(deleteComponent).execute("db-inexistente");

        var result = mockMvc.perform(delete("/components/{name}", "db-inexistente"));

        result
            .andExpect(status().isNotFound())
            .andDo(document("components/excluir-inexistente", responseFields(ProblemDetailDescriptors.problemDetailFields())));
    }
}
