package com.nuclea.catalog.usecase.product;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.nuclea.catalog.exception.ProductNotFoundException;
import com.nuclea.catalog.model.dictionary.DictionaryCategory;
import com.nuclea.catalog.model.dictionary.DictionaryTerm;
import com.nuclea.catalog.model.product.Product;
import com.nuclea.catalog.support.FakeDictionary;
import com.nuclea.catalog.support.FakeProducts;
import com.nuclea.catalog.usecase.validations.ControlledValueResolver;
import com.nuclea.catalog.usecase.validations.SynonymRecorder;
import java.util.List;
import org.junit.jupiter.api.Test;

class UpdateProductUseCaseTest {
    private final Product current = new Product("pcr", "Pagamentos com Cartão", "pagamentos", "cartoes", true);
    private final FakeDictionary dictionary = FakeDictionary.of(
        DictionaryTerm.newTerm(DictionaryCategory.SEGMENTATION, "pagamentos", "Pagamentos"),
        DictionaryTerm.newTerm(DictionaryCategory.SEGMENTATION, "varejo", "Varejo"),
        DictionaryTerm.newTerm(DictionaryCategory.SUB_SEGMENTATION, "cartoes", "Cartões"));
    private final FakeProducts products = FakeProducts.of(current);
    private final UpdateProductUseCase useCase = new UpdateProductUseCase(
        products, products, new ControlledValueResolver(dictionary), new SynonymRecorder(dictionary));

    @Test
    void altera_so_o_label() {
        var updated = useCase.execute("pcr", product -> withLabel(product, "Pagamentos"));

        var expected = new Product("pcr", "Pagamentos", "pagamentos", "cartoes", true);
        assertEquals(expected, updated);
        assertEquals(1, products.updates().size());
        assertArrayEquals(new Product[] {current, expected}, products.updates().getFirst());
    }

    @Test
    void patch_sem_mudanca_nao_grava() {
        var result = useCase.execute("pcr", product -> product);

        assertEquals(current, result);
        assertEquals(List.of(), products.updates());
    }

    @Test
    void desativa_e_reativa_o_produto() {
        var inactive = useCase.execute("pcr", product -> withActive(product, false));
        var reactivated = useCase.execute("pcr", product -> withActive(product, true));

        assertEquals(false, inactive.active());
        assertEquals(current, reactivated);
        assertEquals(2, products.updates().size());
    }

    @Test
    void normaliza_a_segmentacao_alterada_e_registra_o_sinonimo() {
        var updated = useCase.execute("pcr", product -> withSegmentation(product, "VAREJO"));

        assertEquals("varejo", updated.segmentation());
        assertEquals(List.of("VAREJO"), dictionary.findById("segmentation:varejo").orElseThrow().synonyms());
    }

    @Test
    void variacao_que_normaliza_para_o_valor_gravado_nao_grava() {
        var result = useCase.execute("pcr", product -> withSegmentation(product, "PAGAMENTOS"));

        assertEquals(current, result);
        assertEquals(List.of(), products.updates());
    }

    @Test
    void recusa_produto_inexistente() {
        assertThrows(ProductNotFoundException.class, () -> useCase.execute("xyz", product -> product));
    }

    private static Product withLabel(Product product, String label) {
        return new Product(product.name(), label, product.segmentation(), product.subSegmentation(), product.active());
    }

    private static Product withActive(Product product, boolean active) {
        return new Product(
            product.name(), product.label(), product.segmentation(), product.subSegmentation(), active);
    }

    private static Product withSegmentation(Product product, String segmentation) {
        return new Product(
            product.name(), product.label(), segmentation, product.subSegmentation(), product.active());
    }
}
