package com.nuclea.catalog.entrypoint.dictionary;

import static com.nuclea.catalog.support.EntrypointFixtures.aTerm;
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

import com.nuclea.catalog.model.dictionary.DictionaryCategory;
import com.nuclea.catalog.model.dictionary.DictionaryTerm;
import com.nuclea.catalog.support.RestDocsConfiguration;
import com.nuclea.catalog.usecase.dictionary.CreateTerm;
import com.nuclea.catalog.usecase.dictionary.FindTerm;
import com.nuclea.catalog.usecase.dictionary.ListTerms;
import com.nuclea.catalog.usecase.dictionary.SuggestTerms;
import com.nuclea.catalog.usecase.dictionary.TermCreation;
import com.nuclea.catalog.usecase.dictionary.TermOutcome;
import com.nuclea.catalog.usecase.dictionary.TermQuery;
import com.nuclea.catalog.usecase.dictionary.TermSuggestion;
import java.util.List;
import java.util.Optional;
import java.util.Set;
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
@WebMvcTest(DictionaryController.class)
@AutoConfigureRestDocs
@Import(RestDocsConfiguration.class)
class DictionaryControllerDocumentationTest {
    private static final String CATEGORY_DESCRIPTION =
        "Categoria do dicionário; repetível nas sugestões (`category=framework&category=technology`).";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SuggestTerms suggestTerms;

    @MockitoBean
    private ListTerms listTerms;

    @MockitoBean
    private CreateTerm createTerm;

    @MockitoBean
    private FindTerm findTerm;

    private static TermQuery query(String prefix) {
        return new TermQuery(Set.of(DictionaryCategory.TECHNOLOGY), prefix, 10);
    }

    @Test
    void documenta_as_sugestoes_pelo_prefixo_digitado() throws Exception {
        when(suggestTerms.execute(query("post"))).thenReturn(List.of(new TermSuggestion(aTerm(), false)));

        var result = mockMvc.perform(get("/dictionary/suggestions").queryParam("category", "technology").queryParam("prefix", "post"));

        result
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].key").value("postgres"))
            .andDo(document("dictionary/sugerir-por-prefixo",
                queryParameters(
                    parameterWithName("category").description(CATEGORY_DESCRIPTION),
                    parameterWithName("prefix").description("Texto digitado, de 1 a 100 caracteres."),
                    parameterWithName("limit").optional().description("De 1 a 50; o padrão é 10.")),
                responseFields(DictionaryDescriptors.suggestion("[]."))));
    }

    @Test
    void documenta_a_sugestao_exata_de_uma_variacao() throws Exception {
        when(suggestTerms.execute(query("postgresDB"))).thenReturn(List.of(new TermSuggestion(aTerm(), true)));

        var result = mockMvc.perform(get("/dictionary/suggestions").queryParam("category", "technology").queryParam("prefix", "postgresDB"));

        result
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].exact").value(true))
            .andDo(document("dictionary/sugerir-variacao-exata",
                queryParameters(
                    parameterWithName("category").description(CATEGORY_DESCRIPTION),
                    parameterWithName("prefix").description("Variação digitada de um termo existente.")),
                responseFields(DictionaryDescriptors.suggestion("[]."))));
    }

    @Test
    void documenta_a_ausencia_de_sugestoes() throws Exception {
        when(suggestTerms.execute(query("kafka"))).thenReturn(List.of());

        var result = mockMvc.perform(get("/dictionary/suggestions").queryParam("category", "technology").queryParam("prefix", "kafka"));

        result
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isEmpty())
            .andDo(document("dictionary/sugerir-sem-correspondencia"));
    }

    @Test
    void documenta_a_listagem_de_termos_de_uma_categoria() throws Exception {
        when(listTerms.execute(DictionaryCategory.TECHNOLOGY)).thenReturn(List.of(aTerm().withSynonym("postgresDB")));

        var result = mockMvc.perform(get("/dictionary/terms").queryParam("category", "technology"));

        result
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].synonyms[0]").value("postgresDB"))
            .andDo(document("dictionary/listar",
                queryParameters(parameterWithName("category").description("Categoria do dicionário.")),
                responseFields(DictionaryDescriptors.term("[]."))));
    }

    @Test
    void documenta_a_criacao_de_termo_novo_com_location() throws Exception {
        DictionaryTerm kafka = DictionaryTerm.newTerm(DictionaryCategory.TECHNOLOGY, "kafka", "Kafka");
        when(createTerm.execute(any())).thenReturn(new TermCreation(kafka, TermOutcome.CREATED));

        var result = mockMvc.perform(post("/dictionary/terms").contentType(MediaType.APPLICATION_JSON)
            .content("{\"category\":\"technology\",\"label\":\"Kafka\"}"));

        result
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", "/dictionary/terms/technology:kafka"))
            .andExpect(jsonPath("$.synonyms").doesNotExist())
            .andDo(document("dictionary/criar",
                requestFields(DictionaryDescriptors.creation()),
                responseHeaders(headerWithName("Location").description("Caminho do termo criado.")),
                responseFields(DictionaryDescriptors.term(""))));
    }

    @Test
    void documenta_a_variacao_de_termo_existente_como_sinonimo() throws Exception {
        when(createTerm.execute(any())).thenReturn(new TermCreation(aTerm().withSynonym("postgres DB"), TermOutcome.MATCHED));

        var result = mockMvc.perform(post("/dictionary/terms").contentType(MediaType.APPLICATION_JSON)
            .content("{\"category\":\"technology\",\"label\":\"postgres DB\"}"));

        result
            .andExpect(status().isOk())
            .andExpect(header().doesNotExist("Location"))
            .andExpect(jsonPath("$.key").value("postgres"))
            .andDo(document("dictionary/criar-variacao",
                requestFields(DictionaryDescriptors.creation()),
                responseFields(DictionaryDescriptors.term(""))));
    }

    @Test
    void documenta_a_consulta_de_termo_pelo_identificador() throws Exception {
        when(findTerm.execute("technology:postgres")).thenReturn(Optional.of(aTerm()));

        var result = mockMvc.perform(get("/dictionary/terms/{id}", "technology:postgres"));

        result
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.match_keys").doesNotExist())
            .andDo(document("dictionary/consultar",
                pathParameters(parameterWithName("id").description("Identificador `categoria:chave`.")),
                responseFields(DictionaryDescriptors.term(""))));
    }
}
