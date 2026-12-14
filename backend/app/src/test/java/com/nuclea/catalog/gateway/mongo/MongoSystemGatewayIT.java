package com.nuclea.catalog.gateway.mongo;

import static com.nuclea.catalog.gateway.mongo.CatalogDocuments.choice;
import static com.nuclea.catalog.gateway.mongo.CatalogDocuments.item;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

import com.nuclea.catalog.exception.SystemAlreadyExistsException;
import com.nuclea.catalog.model.system.ChosenVersion;
import com.nuclea.catalog.model.system.ProductSystem;
import com.nuclea.catalog.model.system.SystemComponent;
import com.nuclea.catalog.support.MongoIntegrationTest;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.query.Update;

class MongoSystemGatewayIT extends MongoIntegrationTest {
    private static final SystemComponent DATABASE = new SystemComponent("db-firp-core", null, List.of());

    @Autowired
    private MongoSystemGateway gateway;

    private static SystemComponent application(String atlante) {
        return new SystemComponent("connector-cd-plugin", "3", List.of(new ChosenVersion("atlante", atlante)));
    }

    private Document rawSystem(String product) {
        return mongo.findOne(query(where("product").is(product)), Document.class, "systems");
    }

    @Test
    void grava_item_sem_stack_e_sem_versao_sem_os_campos_e_sem_dica_de_tipo() {
        gateway.insert(new ProductSystem("pcr", List.of(DATABASE)));

        Document raw = rawSystem("pcr");

        assertEquals(List.of(new Document("component", "db-firp-core")), raw.getList("components", Document.class));
        assertFalse(raw.containsKey("_class"));
    }

    @Test
    void duas_insercoes_concorrentes_para_o_mesmo_produto_uma_e_gravada_e_a_outra_recusada() throws Exception {
        Callable<Boolean> insertion = () -> {
            try {
                gateway.insert(new ProductSystem("pcr", List.of(DATABASE)));
                return true;
            } catch (SystemAlreadyExistsException refused) {
                return false;
            }
        };
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<Future<Boolean>> results = executor.invokeAll(List.of(insertion, insertion));

            assertEquals(1, results.stream().filter(this::succeeded).count());
        } finally {
            executor.shutdownNow();
        }
        assertEquals(1, mongo.count(query(where("product").is("pcr")), "systems"));
    }

    private boolean succeeded(Future<Boolean> result) {
        try {
            return result.get();
        } catch (Exception failure) {
            throw new IllegalStateException(failure);
        }
    }

    @Test
    void o_mesmo_componente_em_dois_produtos_mantem_a_versao_escolhida_em_cada_um() {
        gateway.insert(new ProductSystem("pcr", List.of(application("1"))));
        gateway.insert(new ProductSystem("sgr", List.of(application("2"))));

        List<ProductSystem> systems = gateway.findByComponent("connector-cd-plugin");

        assertEquals(List.of("1", "2"), systems.stream()
            .map(system -> system.components().getFirst().chosen("atlante").orElseThrow())
            .sorted()
            .toList());
        assertEquals(Optional.empty(), gateway.findByProduct("inexistente"));
    }

    @Test
    void update_com_a_lista_alterada_grava_so_components_e_preserva_os_demais_campos() {
        var previous = new ProductSystem("pcr", List.of(application("1"), DATABASE));
        gateway.insert(previous);
        mongo.updateFirst(query(where("product").is("pcr")), new Update().set("note", "preservada"), "systems");

        gateway.update(previous, new ProductSystem("pcr", List.of(application("2"))));

        assertEquals(new ProductSystem("pcr", List.of(application("2"))), gateway.findByProduct("pcr").orElseThrow());
        assertEquals("preservada", rawSystem("pcr").getString("note"));
    }

    @Test
    void update_com_lista_igual_nao_altera_o_documento() {
        var previous = new ProductSystem("pcr", List.of(application("1")));
        gateway.insert(previous);
        Document before = rawSystem("pcr");

        gateway.update(previous, new ProductSystem("pcr", List.of(application("1"))));

        assertEquals(before, rawSystem("pcr"));
    }

    @Test
    void update_com_lista_vazia_remove_o_campo_components() {
        var previous = new ProductSystem("pcr", List.of(DATABASE));
        gateway.insert(previous);

        gateway.update(previous, new ProductSystem("pcr", List.of()));

        assertFalse(rawSystem("pcr").containsKey("components"));
        assertTrue(gateway.findByProduct("pcr").orElseThrow().components().isEmpty());
    }

    @Test
    void escolha_gravada_pelo_documento_no_formato_do_agents_e_lida_como_dominio() {
        mongo.insert(new Document("product", "pcr")
            .append("components", List.of(item("connector-cd-plugin", "3", choice("atlante", "2")))), "systems");

        assertEquals(new ProductSystem("pcr", List.of(application("2"))), gateway.findByProduct("pcr").orElseThrow());
    }
}
