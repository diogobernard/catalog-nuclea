package com.nuclea.catalog.entrypoint.components;

import static com.nuclea.catalog.support.EntrypointFixtures.aDatabase;
import static com.nuclea.catalog.support.EntrypointFixtures.anApplication;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.restdocs.headers.HeaderDocumentation.headerWithName;
import static org.springframework.restdocs.headers.HeaderDocumentation.requestHeaders;
import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.delete;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.get;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.patch;
import static org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath;
import static org.springframework.restdocs.payload.PayloadDocumentation.requestFields;
import static org.springframework.restdocs.payload.PayloadDocumentation.responseFields;
import static org.springframework.restdocs.request.RequestDocumentation.parameterWithName;
import static org.springframework.restdocs.request.RequestDocumentation.pathParameters;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.nuclea.catalog.model.component.CatalogComponent;
import com.nuclea.catalog.model.component.ComponentUsages;
import com.nuclea.catalog.model.component.IntegrationRef;
import com.nuclea.catalog.model.component.ProductRef;
import com.nuclea.catalog.usecase.component.ComponentPatch;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.restdocs.payload.JsonFieldType;

class ComponentControllerChangesDocumentationTest extends ComponentDocumentationBase {
    private static final String CONTENT_TYPE = "Content-Type";

    private void stubUpdateAppliesPatchTo(CatalogComponent current) {
        when(updateComponent.execute(eq(current.name()), any(ComponentPatch.class)))
            .thenAnswer(call -> call.<ComponentPatch>getArgument(1).applyTo(current));
    }

    @Test
    void documenta_a_alteracao_so_da_descricao() throws Exception {
        stubUpdateAppliesPatchTo(aDatabase());

        var result = mockMvc.perform(patch("/components/{name}", "db-firp-core").contentType(MERGE_PATCH)
            .content("{\"description\":\"Base transacional do FIRP, versão 2\"}"));

        result
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.info.technology").value("postgres"))
            .andDo(document("components/alterar-descricao",
                pathParameters(parameterWithName("name").description("Nome do componente.")),
                requestHeaders(headerWithName(CONTENT_TYPE).description("`application/merge-patch+json` ou `application/json`.")),
                requestFields(fieldWithPath("description").description("`null` ou texto vazio remove a descrição.")),
                responseFields(ComponentDescriptors.resource(""))));
    }

    @Test
    void documenta_a_alteracao_da_stack_com_a_lista_completa() throws Exception {
        stubUpdateAppliesPatchTo(anApplication());
        String body = """
            {"info":{"stack":[{"name":"jboss","version":"8"},
                              {"name":"atlante","available_versions":["1","2","3","4"]}]}}""";

        var result = mockMvc.perform(patch("/components/{name}", "connector-cd-plugin").contentType(MERGE_PATCH).content(body));

        result
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.info.language.name").value("java"))
            .andExpect(jsonPath("$.info.stack[1].available_versions[3]").value("4"))
            .andDo(document("components/alterar-stack",
                requestFields(
                    fieldWithPath("info.stack[].name").type(JsonFieldType.STRING).description("Nome da tecnologia."),
                    fieldWithPath("info.stack[].version").type(JsonFieldType.STRING).optional()
                        .description("Versão fixa; a stack é enviada completa, inclusive os itens que não mudaram."),
                    fieldWithPath("info.stack[].available_versions").type(JsonFieldType.ARRAY).optional()
                        .description("Todas as versões disponíveis do item, com as acrescentadas.")),
                responseFields(ComponentDescriptors.application(""))));
    }

    @Test
    void documenta_a_exclusao_de_componente_sem_uso() throws Exception {
        var result = mockMvc.perform(delete("/components/{name}", "db-firp-core"));

        result
            .andExpect(status().isNoContent())
            .andDo(document("components/excluir",
                pathParameters(parameterWithName("name").description("Nome do componente."))));
        verify(deleteComponent).execute("db-firp-core");
    }

    @Test
    void documenta_os_usos_do_componente() throws Exception {
        var usages = new ComponentUsages(
            "db-firp-core",
            List.of(new ProductRef("pcr", "Pagamentos com Cartão", true)),
            List.of(new IntegrationRef("6763a1f0c2b4e91a5d0f1a20", "pcr", "connector-cd-plugin", "db-firp-core")));
        when(findUsages.execute("db-firp-core")).thenReturn(usages);

        var result = mockMvc.perform(get("/components/{name}/usages", "db-firp-core"));

        result
            .andExpect(status().isOk())
            .andDo(document("components/consultar-usos",
                pathParameters(parameterWithName("name").description("Nome do componente.")),
                responseFields(
                    fieldWithPath("component").type(JsonFieldType.STRING).description("Nome do componente."),
                    fieldWithPath("products[].name").type(JsonFieldType.STRING).description("Sigla do produto cujo sistema contém o componente."),
                    fieldWithPath("products[].label").type(JsonFieldType.STRING).description("Nome de exibição do produto."),
                    fieldWithPath("products[].active").type(JsonFieldType.BOOLEAN).description("`false` para produto desativado."),
                    fieldWithPath("integrations[].id").type(JsonFieldType.STRING).description("Identificador da integração."),
                    fieldWithPath("integrations[].product").type(JsonFieldType.STRING).description("Produto da integração."),
                    fieldWithPath("integrations[].origin_id").type(JsonFieldType.STRING).description("Componente de origem."),
                    fieldWithPath("integrations[].destination_id").type(JsonFieldType.STRING).description("Componente de destino."))));
    }

    @Test
    void documenta_o_componente_sem_nenhum_uso() throws Exception {
        when(findUsages.execute("db-firp-core")).thenReturn(new ComponentUsages("db-firp-core", List.of(), List.of()));

        var result = mockMvc.perform(get("/components/{name}/usages", "db-firp-core"));

        result
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.component").value("db-firp-core"))
            .andExpect(jsonPath("$.products").doesNotExist())
            .andExpect(jsonPath("$.integrations").doesNotExist())
            .andDo(document("components/consultar-usos-vazio",
                responseFields(fieldWithPath("component").type(JsonFieldType.STRING).description("Nome do componente."))));
    }
}
