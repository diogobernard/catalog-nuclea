package com.nuclea.catalog.gateway.mongo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.data.mongodb.core.query.Criteria.where;

import com.nuclea.catalog.exception.ProductNameInUseException;
import com.nuclea.catalog.model.product.Product;
import com.nuclea.catalog.support.MongoIntegrationTest;
import java.util.List;
import java.util.Optional;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

class MongoProductGatewayIT extends MongoIntegrationTest {
    private final Product product = new Product("pcr", "Pagamentos com Cartão", "pagamentos", "cartoes", true);

    @Autowired
    private MongoProductGateway gateway;

    @Test
    void insere_e_consulta_o_produto_gravado_em_snake_case() {
        gateway.insert(product);

        var stored = mongo.findById("pcr", Document.class, "products");

        assertEquals(
            new Document("_id", "pcr")
                .append("label", "Pagamentos com Cartão")
                .append("segmentation", "pagamentos")
                .append("sub_segmentation", "cartoes")
                .append("active", true),
            withoutClass(stored));
        assertEquals(Optional.of(product), gateway.findByName("pcr"));
        assertEquals(Optional.empty(), gateway.findByName("xyz"));
    }

    @Test
    void update_so_do_label_preserva_a_segmentacao_alterada_direto_no_banco() {
        gateway.insert(product);
        var read = gateway.findByName("pcr").orElseThrow();
        mongo.updateFirst(Query.query(where("_id").is("pcr")), Update.update("segmentation", "varejo"), "products");

        gateway.update(read, new Product("pcr", "Pagamentos", "pagamentos", "cartoes", true));

        var current = gateway.findByName("pcr").orElseThrow();
        assertEquals("Pagamentos", current.label());
        assertEquals("varejo", current.segmentation());
    }

    @Test
    void update_sem_mudanca_nao_grava() {
        gateway.insert(product);

        gateway.update(product, product);

        assertEquals(Optional.of(product), gateway.findByName("pcr"));
    }

    @Test
    void desativa_o_produto_e_mantem_active_falso_no_documento() {
        gateway.insert(product);

        gateway.update(product, new Product("pcr", product.label(), "pagamentos", "cartoes", false));

        assertEquals(false, mongo.findById("pcr", Document.class, "products").get("active"));
    }

    @Test
    void sigla_duplicada_vira_excecao_do_dominio() {
        gateway.insert(product);

        assertThrows(ProductNameInUseException.class, () -> gateway.insert(product));
    }

    @Test
    void lista_sem_desativados_por_padrao_e_le_active_ausente_como_ativo() {
        gateway.insert(new Product("zzz", "Z", "pagamentos", "cartoes", true));
        gateway.insert(new Product("old", "Antigo", "pagamentos", "cartoes", false));
        mongo.insert(new Document("_id", "legacy").append("label", "Legado")
            .append("segmentation", "pagamentos").append("sub_segmentation", "cartoes"), "products");

        assertEquals(List.of("legacy", "zzz"), names(gateway.list(false)));
        assertEquals(List.of("legacy", "old", "zzz"), names(gateway.list(true)));
        assertFalse(gateway.list(false).stream().anyMatch(item -> item.name().equals("old")));
    }

    private static List<String> names(List<Product> products) {
        return products.stream().map(Product::name).toList();
    }

    private static Document withoutClass(Document stored) {
        stored.remove("_class");
        return stored;
    }
}
