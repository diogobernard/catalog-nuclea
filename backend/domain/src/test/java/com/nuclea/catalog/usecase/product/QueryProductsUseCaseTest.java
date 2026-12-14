package com.nuclea.catalog.usecase.product;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.nuclea.catalog.model.product.Product;
import com.nuclea.catalog.support.FakeProducts;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class QueryProductsUseCaseTest {
    private final Product active = new Product("pcr", "PCR", "pagamentos", "cartoes", true);
    private final Product inactive = new Product("old", "Antigo", "pagamentos", "cartoes", false);
    private final FakeProducts products = FakeProducts.of(active, inactive);

    @Test
    void consulta_o_produto_pela_sigla() {
        var find = new FindProductUseCase(products);

        assertEquals(Optional.of(inactive), find.execute("old"));
        assertEquals(Optional.empty(), find.execute("xyz"));
    }

    @Test
    void lista_sem_desativados_por_padrao_e_com_eles_quando_pedido() {
        var list = new ListProductsUseCase(products);

        assertEquals(List.of(active), list.execute(false));
        assertEquals(List.of(inactive, active), list.execute(true));
    }
}
