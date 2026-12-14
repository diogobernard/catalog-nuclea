package com.nuclea.catalog.entrypoint.model.products;

import static com.nuclea.catalog.support.EntrypointFixtures.aProduct;
import static com.nuclea.catalog.support.PatchTestSupport.context;
import static com.nuclea.catalog.support.PatchTestSupport.json;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nuclea.catalog.model.product.Product;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ProductMergePatchTest {
    private Product apply(String body) {
        return new ProductMergePatch(json(body), context()).applyTo(aProduct());
    }

    @Test
    void altera_so_o_rotulo() {
        Product result = apply("{\"label\":\"Pagamentos\"}");

        assertEquals(new Product("pcr", "Pagamentos", "pagamentos", "cartoes", true), result);
    }

    @Test
    void desativa_o_produto() {
        assertEquals(false, apply("{\"active\":false}").active());
    }

    @Test
    void reativa_um_produto_desativado() {
        var inactive = new Product("pcr", "Pagamentos com Cartão", "pagamentos", "cartoes", false);

        Product result = new ProductMergePatch(json("{\"active\":true}"), context()).applyTo(inactive);

        assertTrue(result.active());
    }

    @Test
    void altera_a_segmentacao_sem_tocar_nos_demais_atributos() {
        Product result = apply("{\"segmentation\":\"Varejo\"}");

        assertEquals(new Product("pcr", "Pagamentos com Cartão", "Varejo", "cartoes", true), result);
    }

    @Test
    void corpo_vazio_devolve_o_produto_atual() {
        assertEquals(aProduct(), apply("{}"));
    }

    @Test
    void aceita_a_sigla_igual_a_do_caminho() {
        assertEquals(aProduct(), apply("{\"name\":\"pcr\"}"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"{\"name\":\"sgr\"}", "{\"name\":null}"})
    void recusa_a_troca_da_sigla(String body) {
        var erro = assertThrows(IllegalArgumentException.class, () -> apply(body));

        assertTrue(erro.getMessage().contains("identificador"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "{\"label\":null}", "{\"label\":\"\"}", "{\"segmentation\":null}", "{\"sub_segmentation\":null}",
        "{\"active\":null}"})
    void recusa_null_em_campo_obrigatorio(String body) {
        assertThrows(IllegalArgumentException.class, () -> apply(body));
    }

    @Test
    void recusa_valor_com_tipo_incorreto() {
        var erro = assertThrows(IllegalArgumentException.class, () -> apply("{\"active\":\"talvez\"}"));

        assertTrue(erro.getMessage().contains("tipo incorreto"));
    }

    @Test
    void recusa_corpo_que_nao_e_objeto() {
        assertThrows(IllegalArgumentException.class, () -> apply("[\"label\"]"));
    }
}
