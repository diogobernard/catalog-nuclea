package com.nuclea.catalog.entrypoint.search;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.get;
import static org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath;
import static org.springframework.restdocs.payload.PayloadDocumentation.responseFields;
import static org.springframework.restdocs.request.RequestDocumentation.parameterWithName;
import static org.springframework.restdocs.request.RequestDocumentation.queryParameters;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.nuclea.catalog.model.component.ComponentType;
import com.nuclea.catalog.model.graph.TechnologyVersion;
import com.nuclea.catalog.model.graph.VersionSource;
import com.nuclea.catalog.model.search.SearchFilters;
import com.nuclea.catalog.model.search.SearchResult;
import com.nuclea.catalog.model.search.SearchResultItem;
import com.nuclea.catalog.support.ProblemFields;
import com.nuclea.catalog.support.RestDocsConfiguration;
import com.nuclea.catalog.usecase.search.SearchCatalog;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restdocs.test.autoconfigure.AutoConfigureRestDocs;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.restdocs.payload.JsonFieldType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@Tag("integration")
@WebMvcTest(SearchController.class)
@AutoConfigureRestDocs
@Import(RestDocsConfiguration.class)
class SearchControllerDocumentationTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SearchCatalog searchCatalog;

    private static SearchResult atlanteVersionOne() {
        var chosen = new TechnologyVersion("atlante", "1", VersionSource.CHOSEN_IN_PRODUCT);
        var fixed = new TechnologyVersion("jboss", "8", VersionSource.FIXED_IN_COMPONENT);
        return new SearchResult(List.of(
            new SearchResultItem("pcr", "connector-cd-plugin", ComponentType.APPLICATION, List.of(chosen)),
            new SearchResultItem("sgr", "atl.client.batch.01", ComponentType.APPLICATION, List.of(fixed))));
    }

    @Test
    void documenta_os_filtros_combinados_e_a_origem_da_versao() throws Exception {
        var filters = new SearchFilters("pcr", "connector-cd-plugin", "atlante", "1", true);
        when(searchCatalog.execute(filters)).thenReturn(atlanteVersionOne());

        var result = mockMvc.perform(get("/search")
            .param("product", "pcr")
            .param("component", "connector-cd-plugin")
            .param("technology", "atlante")
            .param("version", "1")
            .param("include_inactive", "true"));

        result
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.items[0].technologies[0].source").value("product"))
            .andExpect(jsonPath("$.items[1].technologies[0].source").value("component"))
            .andDo(document(
                "search/filtrar",
                queryParameters(
                    parameterWithName("product").optional().description("Sigla exata do produto."),
                    parameterWithName("component").optional().description("Nome exato do componente."),
                    parameterWithName("technology").optional()
                        .description("Tecnologia, resolvida pela normalização do dicionário (linguagem, framework ou tecnologia)."),
                    parameterWithName("version").optional()
                        .description("Versão da tecnologia filtrada, comparada como texto. Exige `technology`."),
                    parameterWithName("include_inactive").optional()
                        .description("`true` inclui produtos desativados. Padrão: `false`.")),
                responseFields(SearchFields.result())));
    }

    @Test
    void sem_include_inactive_a_busca_exclui_os_produtos_desativados() throws Exception {
        when(searchCatalog.execute(any())).thenReturn(SearchResult.empty());

        mockMvc.perform(get("/search").param("technology", "jboss")).andExpect(status().isOk());

        verify(searchCatalog).execute(new SearchFilters(null, null, "jboss", null, false));
    }

    @Test
    void documenta_o_resultado_vazio_como_objeto_sem_campos() throws Exception {
        when(searchCatalog.execute(any())).thenReturn(SearchResult.empty());

        mockMvc.perform(get("/search").param("technology", "cobol"))
            .andExpect(status().isOk())
            .andExpect(content().json("{}", true))
            .andDo(document("search/sem-correspondencia", responseFields()));
    }

    @Test
    void documenta_o_item_de_componente_fora_de_qualquer_sistema_sem_produto() throws Exception {
        var pending = new TechnologyVersion("atlante", null, VersionSource.CHOSEN_IN_PRODUCT);
        var item = new SearchResultItem(null, "atl.client.batch.01", ComponentType.APPLICATION, List.of(pending));
        when(searchCatalog.execute(any())).thenReturn(new SearchResult(List.of(item)));

        mockMvc.perform(get("/search").param("technology", "atlante"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.items[0].product").doesNotExist())
            .andExpect(jsonPath("$.items[0].technologies[0].version").doesNotExist())
            .andExpect(jsonPath("$.items[0].technologies[0].source").value("product"))
            .andDo(document("search/componente-sem-produto", responseFields(SearchFields.result())));
    }

    @Test
    void documenta_a_recusa_de_versao_sem_tecnologia() throws Exception {
        when(searchCatalog.execute(any())).thenThrow(new IllegalArgumentException("Informe a tecnologia (technology) para filtrar por versão"));

        mockMvc.perform(get("/search").param("version", "1"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("invalid-request"))
            .andDo(document("search/versao-sem-tecnologia", responseFields(ProblemFields.withExtensions(ProblemFields.errors()))));
    }
}
