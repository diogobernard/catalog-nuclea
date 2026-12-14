package com.nuclea.catalog.model.product;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.nuclea.catalog.exception.ProductInactiveException;
import com.nuclea.catalog.model.dictionary.ControlledValue;
import com.nuclea.catalog.model.dictionary.DictionaryCategory;
import com.nuclea.catalog.model.dictionary.DictionaryTerm;
import com.nuclea.catalog.model.dictionary.Resolution;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class ProductTest {
    private static Product aProduct(boolean active) {
        return new Product("pcr", "Pagamentos com Cartão", "Pagamentos", "cartoes", active);
    }

    @Test
    void aceita_sigla_com_letras_minusculas_numeros_e_hifen() {
        assertDoesNotThrow(() -> new Product("pcr-2", "Rótulo", "pagamentos", "cartoes", true));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"PCR", "p cr", "pcr_1"})
    void recusa_sigla_fora_do_formato(String name) {
        assertThrows(IllegalArgumentException.class, () -> new Product(name, "Rótulo", "a", "b", true));
    }

    @Test
    void recusa_rotulo_em_branco() {
        assertThrows(IllegalArgumentException.class, () -> new Product("pcr", " ", "a", "b", true));
    }

    @Test
    void recusa_segmentacao_e_subsegmentacao_em_branco() {
        assertThrows(IllegalArgumentException.class, () -> new Product("pcr", "x", "", "b", true));
        assertThrows(IllegalArgumentException.class, () -> new Product("pcr", "x", "a", null, true));
    }

    @Test
    void produto_ativo_aceita_alteracoes() {
        assertDoesNotThrow(() -> aProduct(true).requireActive());
    }

    @Test
    void produto_desativado_recusa_alteracoes() {
        assertThrows(ProductInactiveException.class, () -> aProduct(false).requireActive());
    }

    @Test
    void substitui_as_segmentacoes_pelas_chaves_resolvidas() {
        var product = aProduct(true);
        List<ControlledValue> values = product.controlledValues();
        var terms = Map.of(
            values.get(0), DictionaryTerm.newTerm(DictionaryCategory.SEGMENTATION, "pagamentos", "Pagamentos"),
            values.get(1), DictionaryTerm.newTerm(DictionaryCategory.SUB_SEGMENTATION, "cartoes", "Cartões"));

        var resolved = product.withResolvedValues(new Resolution(terms, List.of()));

        assertEquals(new Product("pcr", "Pagamentos com Cartão", "pagamentos", "cartoes", true), resolved);
        assertEquals("segmentation", values.get(0).field());
    }
}
