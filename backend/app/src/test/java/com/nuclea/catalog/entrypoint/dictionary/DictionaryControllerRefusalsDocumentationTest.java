package com.nuclea.catalog.entrypoint.dictionary;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.get;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.post;
import static org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath;
import static org.springframework.restdocs.payload.PayloadDocumentation.responseFields;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.nuclea.catalog.exception.TermKeyInUseException;
import com.nuclea.catalog.support.ProblemDetailDescriptors;
import com.nuclea.catalog.support.ProblemExtensionDescriptors;
import com.nuclea.catalog.support.RestDocsConfiguration;
import com.nuclea.catalog.usecase.dictionary.CreateTerm;
import com.nuclea.catalog.usecase.dictionary.FindTerm;
import com.nuclea.catalog.usecase.dictionary.ListTerms;
import com.nuclea.catalog.usecase.dictionary.SuggestTerms;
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

@Tag("integration")
@WebMvcTest(DictionaryController.class)
@AutoConfigureRestDocs
@Import(RestDocsConfiguration.class)
class DictionaryControllerRefusalsDocumentationTest {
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

    @Test
    void documenta_a_chave_ja_usada_por_outro_termo() throws Exception {
        when(createTerm.execute(any())).thenThrow(new TermKeyInUseException("postgres", "technology:postgres"));

        var result = mockMvc.perform(post("/dictionary/terms").contentType(MediaType.APPLICATION_JSON)
            .content("{\"category\":\"framework\",\"key\":\"postgres\",\"label\":\"Postgres\"}"));

        result
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("term-key-in-use"))
            .andDo(document("dictionary/criar-chave-em-uso", responseFields(ProblemExtensionDescriptors.with(
                fieldWithPath("existing_id").type(JsonFieldType.STRING).description("Termo que já usa a chave.")))));
    }

    @Test
    void documenta_o_rotulo_sem_chave_derivavel() throws Exception {
        var result = mockMvc.perform(post("/dictionary/terms").contentType(MediaType.APPLICATION_JSON)
            .content("{\"category\":\"language\",\"label\":\"+++\"}"));

        result
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("invalid-request"))
            .andDo(document("dictionary/criar-sem-chave", responseFields(ProblemExtensionDescriptors.invalidRequest())));
    }

    @Test
    void documenta_a_sugestao_sem_categoria() throws Exception {
        var result = mockMvc.perform(get("/dictionary/suggestions").queryParam("prefix", "post"));

        result
            .andExpect(status().isBadRequest())
            .andDo(document("dictionary/sugerir-sem-categoria", responseFields(ProblemExtensionDescriptors.invalidRequest())));
    }

    @Test
    void documenta_a_consulta_de_termo_inexistente() throws Exception {
        when(findTerm.execute("technology:cobol")).thenReturn(Optional.empty());

        var result = mockMvc.perform(get("/dictionary/terms/{id}", "technology:cobol"));

        result
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("term-not-found"))
            .andDo(document("dictionary/consultar-inexistente",
                responseFields(ProblemDetailDescriptors.problemDetailFields())));
    }

    @Test
    void documenta_a_listagem_com_categoria_invalida() throws Exception {
        var result = mockMvc.perform(get("/dictionary/terms").queryParam("category", "cor"));

        result
            .andExpect(status().isBadRequest())
            .andDo(document("dictionary/listar-categoria-invalida",
                responseFields(ProblemExtensionDescriptors.invalidRequest())));
    }
}
