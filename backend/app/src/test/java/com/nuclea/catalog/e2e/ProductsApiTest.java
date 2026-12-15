package com.nuclea.catalog.e2e;

import static com.nuclea.catalog.e2e.JsonAssertions.assertSameExcept;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.bson.Document;

class ProductsApiTest extends E2ETest {
    private static final String NEW_PRODUCT = """
        {"name": "%s", "label": "Pagamentos com Cartão", "segmentation": "Pagamentos", "sub_segmentation": "cartoes"}""";

    @Test
    void cria_produto_com_location_normaliza_a_segmentacao_e_consulta_pela_location() {
        String name = unique("pcr");

        ApiResponse created = api.post("/products", NEW_PRODUCT.formatted(name));
        ApiResponse found = api.get(created.location());

        assertEquals(201, created.status());
        assertEquals("/products/" + name, created.location());
        assertEquals("pagamentos", created.text("/segmentation"));
        assertEquals(true, created.body().path("active").asBoolean());
        assertEquals(created.body(), found.body());
    }

    @Test
    void grava_o_documento_em_snake_case_com_a_sigla_como_id() {
        String name = catalog.product(unique("pcr"));

        Document document = stored.storedWellFormed("products", name);

        assertEquals("pagamentos", document.getString("segmentation"));
        assertEquals("cartoes", document.getString("sub_segmentation"));
        assertEquals(true, document.getBoolean("active"));
    }

    @Test
    void lista_o_produto_criado_e_recusa_a_sigla_repetida_e_a_inexistente() {
        String name = catalog.product(unique("pcr"));

        ApiResponse list = api.get("/products");
        ApiResponse repeated = api.post("/products", NEW_PRODUCT.formatted(name));
        ApiResponse missing = api.get("/products/inexistente");

        assertTrue(list.body().findValuesAsString("name").contains(name));
        assertEquals(409, repeated.status());
        assertEquals("product-name-in-use", repeated.code());
        assertEquals(404, missing.status());
        assertEquals("product-not-found", missing.code());
    }

    @Test
    void altera_so_o_rotulo_e_mantem_os_demais_atributos() {
        String name = catalog.product(unique("pcr"));
        ApiResponse before = api.get("/products/" + name);

        ApiResponse patched = api.patch("/products/" + name, "{\"label\": \"Pagamentos\"}");
        ApiResponse after = api.get("/products/" + name);

        assertEquals(200, patched.status());
        assertEquals("Pagamentos", after.text("/label"));
        assertSameExcept(before.body(), after.body(), "/label");
        assertEquals(patched.body(), after.body());
        assertEquals("Pagamentos", stored.storedWellFormed("products", name).getString("label"));
    }

    @Test
    void patch_vazio_nao_muda_nada() {
        String name = catalog.product(unique("pcr"));
        ApiResponse before = api.get("/products/" + name);

        ApiResponse patched = api.patch("/products/" + name, "{}");

        assertEquals(200, patched.status());
        assertEquals(before.body(), patched.body());
        assertEquals(before.body(), api.get("/products/" + name).body());
    }

    @Test
    void recusa_null_em_campo_obrigatorio_e_sigla_divergente() {
        String name = catalog.product(unique("pcr"));

        ApiResponse nullLabel = api.patch("/products/" + name, "{\"label\": null}");
        ApiResponse otherName = api.patch("/products/" + name, "{\"name\": \"outra\"}");

        assertEquals(400, nullLabel.status());
        assertEquals("invalid-request", nullLabel.code());
        assertEquals(400, otherName.status());
        assertEquals("invalid-request", otherName.code());
    }

    @Test
    void recusa_segmentacao_sem_termo_no_dicionario() {
        ApiResponse refused = api.patch("/products/" + catalog.product(unique("pcr")), "{\"segmentation\": \"varejo\"}");

        assertEquals(422, refused.status());
        assertEquals("unknown-term", refused.code());
        assertEquals("varejo", refused.text("/value"));
    }

    @Test
    void desativa_o_produto_oculta_da_lista_e_reativa() {
        String name = catalog.product(unique("pcr"));

        ApiResponse disabled = api.patch("/products/" + name, "{\"active\": false}");
        ApiResponse hidden = api.get("/products");
        ApiResponse included = api.get("/products?include_inactive=true");
        ApiResponse enabled = api.patch("/products/" + name, "{\"active\": true}");

        assertEquals(false, disabled.body().path("active").asBoolean());
        assertTrue(disabled.has("/active"));
        assertFalse(hidden.body().findValuesAsString("name").contains(name));
        assertTrue(included.body().findValuesAsString("name").contains(name));
        assertTrue(api.get("/products").body().findValuesAsString("name").contains(name));
        assertEquals(true, enabled.body().path("active").asBoolean());
    }
}
