package com.nuclea.catalog.entrypoint.model.patch;

import static com.nuclea.catalog.support.PatchTestSupport.context;
import static com.nuclea.catalog.support.PatchTestSupport.json;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nuclea.catalog.entrypoint.model.products.ProductRequest;
import com.nuclea.catalog.entrypoint.model.products.ProductResponse;
import com.nuclea.catalog.support.EntrypointFixtures;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PatchContextTest {
    private final PatchContext context = context();

    @Test
    void aplica_o_corpo_sobre_a_representacao_atual() {
        var current = ProductResponse.fromDomain(EntrypointFixtures.aProduct());

        var merged = context.merge(current, json("{\"label\":\"Pagamentos\"}"));

        assertEquals("Pagamentos", merged.path("label").asString());
        assertEquals("cartoes", merged.path("sub_segmentation").asString());
    }

    @ParameterizedTest
    @ValueSource(strings = {"[]", "\"texto\"", "null", "1"})
    void recusa_corpo_que_nao_e_objeto(String body) {
        var current = ProductResponse.fromDomain(EntrypointFixtures.aProduct());

        assertThrows(IllegalArgumentException.class, () -> context.merge(current, json(body)));
    }

    @Test
    void recusa_corpo_ausente() {
        var current = ProductResponse.fromDomain(EntrypointFixtures.aProduct());

        assertThrows(IllegalArgumentException.class, () -> context.merge(current, null));
    }

    @Test
    void aceita_identificador_igual_ao_atual() {
        assertDoesNotThrow(() -> context.requireUnchanged(json("{\"name\":\"pcr\"}"), "name", "pcr"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"{\"name\":\"sgr\"}", "{}", "{\"name\":1}"})
    void recusa_identificador_alterado_ou_removido(String merged) {
        var erro = assertThrows(IllegalArgumentException.class,
            () -> context.requireUnchanged(json(merged), "name", "pcr"));

        assertTrue(erro.getMessage().contains("identificador"));
    }

    @Test
    void aceita_campo_obrigatorio_mantido() {
        assertDoesNotThrow(() -> context.requireKept(json("{\"active\":false}"), "active"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{\"active\":null}"})
    void recusa_campo_obrigatorio_removido(String merged) {
        assertThrows(IllegalArgumentException.class, () -> context.requireKept(json(merged), "active"));
    }

    @Test
    void recusa_requisicao_com_campos_invalidos_listando_os_campos() {
        var request = new ProductRequest("pcr", " ", "pagamentos", null, true);

        var erro = assertThrows(IllegalArgumentException.class, () -> context.requireValid(request));

        assertTrue(erro.getMessage().endsWith("label, subSegmentation"));
    }

    @Test
    void aceita_requisicao_valida() {
        var request = new ProductRequest("pcr", "Pagamentos", "pagamentos", "cartoes", true);

        assertDoesNotThrow(() -> context.requireValid(request));
    }
}
