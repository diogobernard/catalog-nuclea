package com.nuclea.catalog.usecase.product;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.nuclea.catalog.exception.ProductNameInUseException;
import com.nuclea.catalog.exception.UnknownDictionaryTermException;
import com.nuclea.catalog.model.dictionary.DictionaryCategory;
import com.nuclea.catalog.model.dictionary.DictionaryTerm;
import com.nuclea.catalog.model.product.Product;
import com.nuclea.catalog.support.FakeDictionary;
import com.nuclea.catalog.support.FakeProducts;
import com.nuclea.catalog.usecase.validations.ControlledValueResolver;
import com.nuclea.catalog.usecase.validations.SynonymRecorder;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class CreateProductUseCaseTest {
    private final List<String> events = new ArrayList<>();
    private final FakeDictionary dictionary = new FakeDictionary(
        events,
        DictionaryTerm.newTerm(DictionaryCategory.SEGMENTATION, "pagamentos", "Pagamentos"),
        DictionaryTerm.newTerm(DictionaryCategory.SUB_SEGMENTATION, "cartoes", "Cartões"));
    private final FakeProducts products = new FakeProducts(events);
    private final CreateProductUseCase useCase = new CreateProductUseCase(
        products, products, new ControlledValueResolver(dictionary), new SynonymRecorder(dictionary));

    @Test
    void grava_produto_com_segmentacoes_normalizadas_e_registra_os_sinonimos_depois() {
        var saved = useCase.execute(new Product("pcr", "Pagamentos com Cartão", "PAGAMENTOS", "Cartões", true));

        assertEquals(new Product("pcr", "Pagamentos com Cartão", "pagamentos", "cartoes", true), saved);
        assertEquals(List.of(saved), products.products());
        assertEquals(List.of("produto:pcr", "sinonimo:segmentation:pagamentos:PAGAMENTOS"), events);
    }

    @Test
    void recusa_sigla_em_uso_sem_gravar() {
        var existing = new Product("pcr", "Existente", "pagamentos", "cartoes", true);
        var repeated = new FakeProducts(events, existing);
        var repeatedUseCase = new CreateProductUseCase(
            repeated, repeated, new ControlledValueResolver(dictionary), new SynonymRecorder(dictionary));

        assertThrows(
            ProductNameInUseException.class,
            () -> repeatedUseCase.execute(new Product("pcr", "Outro", "pagamentos", "cartoes", true)));

        assertEquals(List.of(existing), repeated.products());
    }

    @Test
    void recusa_segmentacao_sem_termo_sem_gravar() {
        var unknown = new Product("pcr", "Pagamentos", "inexistente", "cartoes", true);

        assertThrows(UnknownDictionaryTermException.class, () -> useCase.execute(unknown));

        assertEquals(List.of(), products.products());
    }
}
