package com.nuclea.catalog.entrypoint.products;

import static com.nuclea.catalog.support.EntrypointFixtures.aProduct;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.get;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.patch;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.post;
import static org.springframework.restdocs.payload.PayloadDocumentation.responseFields;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.nuclea.catalog.entrypoint.model.patch.PatchContext;
import com.nuclea.catalog.exception.ProductNameInUseException;
import com.nuclea.catalog.exception.UnknownDictionaryTermException;
import com.nuclea.catalog.model.dictionary.ControlledValue;
import com.nuclea.catalog.model.dictionary.DictionaryCategory;
import com.nuclea.catalog.support.ProblemDetailDescriptors;
import com.nuclea.catalog.support.ProblemExtensionDescriptors;
import com.nuclea.catalog.support.RestDocsConfiguration;
import com.nuclea.catalog.usecase.product.CreateProduct;
import com.nuclea.catalog.usecase.product.FindProduct;
import com.nuclea.catalog.usecase.product.ListProducts;
import com.nuclea.catalog.usecase.product.ProductPatch;
import com.nuclea.catalog.usecase.product.UpdateProduct;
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
@WebMvcTest({ProductController.class, ProductWriteController.class})
@AutoConfigureRestDocs
@Import({RestDocsConfiguration.class, PatchContext.class})
class ProductControllerRefusalsDocumentationTest {
    private static final MediaType MERGE_PATCH = MediaType.valueOf("application/merge-patch+json");
    private static final String NEW_PRODUCT = """
        {"name":"pcr","label":"Pagamentos com Cartão","segmentation":"pagamentos","sub_segmentation":"cartoes"}""";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CreateProduct createProduct;

    @MockitoBean
    private ListProducts listProducts;

    @MockitoBean
    private FindProduct findProduct;

    @MockitoBean
    private UpdateProduct updateProduct;

    @Test
    void documenta_a_consulta_de_produto_inexistente() throws Exception {
        when(findProduct.execute("sgr")).thenReturn(Optional.empty());

        var result = mockMvc.perform(get("/products/{name}", "sgr"));

        result
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("product-not-found"))
            .andDo(document("products/consultar-inexistente",
                responseFields(ProblemDetailDescriptors.problemDetailFields())));
    }

    @Test
    void documenta_a_sigla_ja_cadastrada() throws Exception {
        when(createProduct.execute(any())).thenThrow(new ProductNameInUseException("pcr"));

        var result = mockMvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON).content(NEW_PRODUCT));

        result
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("product-name-in-use"))
            .andDo(document("products/criar-sigla-em-uso",
                responseFields(ProblemDetailDescriptors.problemDetailFields())));
    }

    @Test
    void documenta_a_segmentacao_sem_termo_no_dicionario() throws Exception {
        var controlled = new ControlledValue("segmentation", Set.of(DictionaryCategory.SEGMENTATION), "varejo");
        when(createProduct.execute(any())).thenThrow(new UnknownDictionaryTermException(controlled));

        var result = mockMvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON).content(NEW_PRODUCT));

        result
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.code").value("unknown-term"))
            .andDo(document("products/criar-segmentacao-inexistente",
                responseFields(ProblemExtensionDescriptors.unknownTerm())));
    }

    @Test
    void documenta_a_criacao_sem_campos_obrigatorios() throws Exception {
        var result = mockMvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"pcr\"}"));

        result
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("invalid-request"))
            .andDo(document("products/criar-campo-ausente", responseFields(ProblemExtensionDescriptors.invalidRequest())));
    }

    @Test
    void documenta_a_recusa_de_troca_da_sigla() throws Exception {
        when(updateProduct.execute(eq("pcr"), any(ProductPatch.class)))
            .thenAnswer(call -> call.<ProductPatch>getArgument(1).applyTo(aProduct()));

        var result = mockMvc.perform(patch("/products/{name}", "pcr").contentType(MERGE_PATCH).content("{\"name\":\"sgr\"}"));

        result
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("invalid-request"))
            .andDo(document("products/alterar-sigla-divergente", responseFields(ProblemExtensionDescriptors.invalidRequest())));
    }
}
