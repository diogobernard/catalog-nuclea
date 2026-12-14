package com.nuclea.catalog.entrypoint.model.products;

import static com.nuclea.catalog.support.EntrypointFixtures.aProduct;
import static com.nuclea.catalog.support.EntrypointFixtures.anInactiveProduct;
import static com.nuclea.catalog.support.PatchTestSupport.json;
import static com.nuclea.catalog.support.PatchTestSupport.mapper;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ProductDtoTest {
    @Test
    void request_sem_active_cria_produto_ativo() {
        var request = new ProductRequest("pcr", "Pagamentos com Cartão", "pagamentos", "cartoes", null);

        assertEquals(aProduct(), request.toDomain());
    }

    @Test
    void request_com_active_falso_cria_produto_desativado() {
        var request = new ProductRequest("pcr", "Pagamentos com Cartão", "pagamentos", "cartoes", false);

        assertEquals(anInactiveProduct(), request.toDomain());
    }

    @Test
    void request_com_sigla_fora_do_formato_e_recusada_pelo_dominio() {
        var request = new ProductRequest("PCR", "Pagamentos", "pagamentos", "cartoes", true);

        assertThrows(IllegalArgumentException.class, request::toDomain);
    }

    @Test
    void request_le_sub_segmentation_em_snake_case() {
        var request = mapper().readValue(
            "{\"name\":\"pcr\",\"label\":\"x\",\"segmentation\":\"a\",\"sub_segmentation\":\"b\"}", ProductRequest.class);

        assertEquals("b", request.subSegmentation());
    }

    @Test
    void response_preserva_os_atributos_do_produto() {
        var response = ProductResponse.fromDomain(aProduct());

        assertEquals(new ProductResponse("pcr", "Pagamentos com Cartão", "pagamentos", "cartoes", true), response);
    }

    @Test
    void response_serializa_em_snake_case_e_mantem_active_falso() {
        var tree = mapper().valueToTree(ProductResponse.fromDomain(anInactiveProduct()));

        assertEquals(json("{\"name\":\"pcr\",\"label\":\"Pagamentos com Cartão\",\"segmentation\":\"pagamentos\","
            + "\"sub_segmentation\":\"cartoes\",\"active\":false}"), tree);
        assertFalse(tree.path("active").asBoolean());
        assertTrue(tree.has("sub_segmentation"));
    }
}
