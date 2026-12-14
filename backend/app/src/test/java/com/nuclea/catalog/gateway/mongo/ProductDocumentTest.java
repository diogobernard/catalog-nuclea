package com.nuclea.catalog.gateway.mongo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nuclea.catalog.model.product.Product;
import org.bson.Document;
import org.junit.jupiter.api.Test;

class ProductDocumentTest {
    private final Product product = new Product("pcr", "Pagamentos com Cartão", "pagamentos", "cartoes", true);

    @Test
    void converte_ida_e_volta_sem_perda() {
        assertEquals(product, ProductDocument.fromDomain(product).toDomain());
    }

    @Test
    void le_active_ausente_como_verdadeiro() {
        var legacy = new ProductDocument("pcr", "PCR", "pagamentos", "cartoes", null);

        assertTrue(legacy.toDomain().active());
    }

    @Test
    void mantem_active_falso_como_valor() {
        var inactive = new Product("pcr", "PCR", "pagamentos", "cartoes", false);

        assertEquals(false, ProductDocument.fromDomain(inactive).active());
        assertEquals(false, ProductDocument.fromDomain(inactive).toDomain().active());
    }

    @Test
    void changes_so_inclui_o_label_alterado() {
        var updated = new Product("pcr", "Pagamentos", "pagamentos", "cartoes", true);

        var update = ProductDocument.changes(product, updated).getUpdateObject();

        assertEquals(new Document("$set", new Document("label", "Pagamentos")), update);
    }

    @Test
    void changes_inclui_todos_os_atributos_alterados() {
        var updated = new Product("pcr", "PCR", "varejo", "lojas", false);

        var update = ProductDocument.changes(product, updated).getUpdateObject();

        var expected = new Document("label", "PCR")
            .append("segmentation", "varejo")
            .append("sub_segmentation", "lojas")
            .append("active", false);
        assertEquals(new Document("$set", expected), update);
    }

    @Test
    void changes_fica_vazio_sem_mudanca() {
        assertTrue(ProductDocument.changes(product, product).getUpdateObject().isEmpty());
    }
}
