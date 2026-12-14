package com.nuclea.catalog.entrypoint.products;

import static com.nuclea.catalog.support.EntrypointFixtures.aProduct;
import static com.nuclea.catalog.support.EntrypointFixtures.anInactiveProduct;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.restdocs.headers.HeaderDocumentation.headerWithName;
import static org.springframework.restdocs.headers.HeaderDocumentation.requestHeaders;
import static org.springframework.restdocs.headers.HeaderDocumentation.responseHeaders;
import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.get;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.patch;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.post;
import static org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath;
import static org.springframework.restdocs.payload.PayloadDocumentation.requestFields;
import static org.springframework.restdocs.payload.PayloadDocumentation.responseFields;
import static org.springframework.restdocs.request.RequestDocumentation.parameterWithName;
import static org.springframework.restdocs.request.RequestDocumentation.pathParameters;
import static org.springframework.restdocs.request.RequestDocumentation.queryParameters;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.nuclea.catalog.entrypoint.model.patch.PatchContext;
import com.nuclea.catalog.model.product.Product;
import com.nuclea.catalog.support.RestDocsConfiguration;
import com.nuclea.catalog.usecase.product.CreateProduct;
import com.nuclea.catalog.usecase.product.FindProduct;
import com.nuclea.catalog.usecase.product.ListProducts;
import com.nuclea.catalog.usecase.product.ProductPatch;
import com.nuclea.catalog.usecase.product.UpdateProduct;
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
@WebMvcTest({ProductController.class, ProductWriteController.class})
@AutoConfigureRestDocs
@Import({RestDocsConfiguration.class, PatchContext.class})
class ProductControllerDocumentationTest {
    private static final MediaType MERGE_PATCH = MediaType.valueOf("application/merge-patch+json");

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
    void documenta_a_listagem_de_produtos() throws Exception {
        when(listProducts.execute(false)).thenReturn(List.of(aProduct()));

        var result = mockMvc.perform(get("/products"));

        result
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].name").value("pcr"))
            .andDo(document("products/listar",
                queryParameters(parameterWithName("include_inactive").optional()
                    .description("`true` inclui os produtos desativados; o padrão é `false`.")),
                responseFields(ProductDescriptors.response("[]."))));
    }

    @Test
    void documenta_a_listagem_com_produtos_desativados() throws Exception {
        when(listProducts.execute(true)).thenReturn(List.of(anInactiveProduct()));

        var result = mockMvc.perform(get("/products").queryParam("include_inactive", "true"));

        result
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].active").value(false))
            .andDo(document("products/listar-com-desativados",
                queryParameters(parameterWithName("include_inactive").description("Inclui os desativados."))));
    }

    @Test
    void documenta_a_listagem_vazia() throws Exception {
        when(listProducts.execute(false)).thenReturn(List.of());

        var result = mockMvc.perform(get("/products"));

        result.andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty()).andDo(document("products/listar-vazio"));
    }

    @Test
    void documenta_a_criacao_com_location_e_valores_normalizados() throws Exception {
        when(createProduct.execute(any())).thenReturn(aProduct());
        String body = """
            {"name":"pcr","label":"Pagamentos com Cartão","segmentation":"Pagamentos","sub_segmentation":"cartoes"}""";

        var result = mockMvc.perform(post("/products").contentType(MediaType.APPLICATION_JSON).content(body));

        result
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", "/products/pcr"))
            .andExpect(jsonPath("$.segmentation").value("pagamentos"))
            .andDo(document("products/criar",
                requestFields(ProductDescriptors.creation()),
                responseHeaders(headerWithName("Location").description("Caminho do produto criado.")),
                responseFields(ProductDescriptors.response(""))));
    }

    @Test
    void documenta_a_consulta_de_produto() throws Exception {
        when(findProduct.execute("pcr")).thenReturn(Optional.of(aProduct()));

        var result = mockMvc.perform(get("/products/{name}", "pcr"));

        result
            .andExpect(status().isOk())
            .andDo(document("products/consultar",
                pathParameters(parameterWithName("name").description("Sigla do produto.")),
                responseFields(ProductDescriptors.response(""))));
    }

    @Test
    void documenta_a_alteracao_so_do_rotulo() throws Exception {
        stubUpdateAppliesPatchTo(aProduct());

        var result = mockMvc.perform(patch("/products/{name}", "pcr").contentType(MERGE_PATCH).content("{\"label\":\"Pagamentos\"}"));

        result
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.label").value("Pagamentos"))
            .andExpect(jsonPath("$.segmentation").value("pagamentos"))
            .andDo(document("products/alterar-rotulo",
                pathParameters(parameterWithName("name").description("Sigla do produto.")),
                requestHeaders(headerWithName("Content-Type").description("`application/merge-patch+json` ou `application/json`.")),
                requestFields(fieldWithPath("label").description("Novo nome de exibição; os demais atributos ficam como estão.")),
                responseFields(ProductDescriptors.response(""))));
    }

    @Test
    void documenta_a_desativacao_do_produto() throws Exception {
        stubUpdateAppliesPatchTo(aProduct());

        var result = mockMvc.perform(patch("/products/{name}", "pcr").contentType(MERGE_PATCH).content("{\"active\":false}"));

        result
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.active").value(false))
            .andDo(document("products/desativar",
                pathParameters(parameterWithName("name").description("Sigla do produto.")),
                requestFields(fieldWithPath("active").description("`false` desativa o produto; `true` o reativa.")),
                responseFields(ProductDescriptors.response(""))));
    }

    private void stubUpdateAppliesPatchTo(Product current) {
        when(updateProduct.execute(eq("pcr"), any(ProductPatch.class)))
            .thenAnswer(call -> call.<ProductPatch>getArgument(1).applyTo(current));
    }
}
