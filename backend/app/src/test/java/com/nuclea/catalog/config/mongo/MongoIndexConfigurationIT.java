package com.nuclea.catalog.config.mongo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nuclea.catalog.support.MongoIntegrationTest;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.core.index.IndexField;
import org.springframework.data.mongodb.core.index.IndexInfo;

class MongoIndexConfigurationIT extends MongoIntegrationTest {
    @Test
    void cria_na_subida_os_indices_de_components() {
        assertIndex("components", List.of("type"), false);
        assertIndex("components", List.of("info.language.name"), false);
        assertIndex("components", List.of("info.stack.name"), false);
        assertIndex("components", List.of("info.technology"), false);
    }

    @Test
    void cria_na_subida_os_indices_de_systems_com_o_produto_unico() {
        assertIndex("systems", List.of("product"), true);
        assertIndex("systems", List.of("components.stack.name", "components.stack.version"), false);
        assertIndex("systems", List.of("components.component"), false);
    }

    @Test
    void cria_na_subida_os_indices_de_integrations_com_a_ligacao_unica() {
        assertIndex("integrations", List.of("product", "origin_id", "destination_id"), true);
        assertIndex("integrations", List.of("origin_id"), false);
        assertIndex("integrations", List.of("destination_id"), false);
    }

    @Test
    void cria_na_subida_o_indice_unico_do_dicionario_por_categoria_e_forma_de_comparacao() {
        assertIndex("dictionary", List.of("category", "match_keys"), true);
    }

    private void assertIndex(String collection, List<String> fields, boolean unique) {
        Map<List<String>, Boolean> indexes = mongo.indexOps(collection).getIndexInfo().stream()
            .collect(Collectors.toMap(this::fieldsOf, IndexInfo::isUnique));

        assertTrue(indexes.containsKey(fields), collection + " sem o índice " + fields);
        assertEquals(unique, indexes.get(fields), collection + " " + fields);
    }

    private List<String> fieldsOf(IndexInfo index) {
        return index.getIndexFields().stream().map(IndexField::getKey).toList();
    }
}
