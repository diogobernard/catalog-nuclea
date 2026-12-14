package com.nuclea.catalog.gateway.mongo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nuclea.catalog.model.dictionary.DictionaryCategory;
import com.nuclea.catalog.model.dictionary.DictionaryTerm;
import java.util.List;
import org.junit.jupiter.api.Test;

class DictionaryTermDocumentTest {
    private final DictionaryTerm term = new DictionaryTerm(
        DictionaryCategory.TECHNOLOGY, "postgres", "PostgreSQL", List.of("postgresDB"), true);

    @Test
    void converte_ida_e_volta_com_o_identificador_e_as_formas_de_comparacao() {
        var document = DictionaryTermDocument.fromDomain(term);

        assertEquals("technology:postgres", document.id());
        assertEquals(List.of("postgres", "postgresdb", "postgresql"), document.matchKeys());
        assertEquals(term, document.toDomain());
    }

    @Test
    void omite_sinonimos_vazios_e_le_o_campo_ausente_como_lista_vazia() {
        var withoutSynonyms = DictionaryTerm.newTerm(DictionaryCategory.LANGUAGE, "java", "Java");

        var document = DictionaryTermDocument.fromDomain(withoutSynonyms);

        assertNull(document.synonyms());
        assertEquals(List.of(), document.toDomain().synonyms());
    }

    @Test
    void le_active_ausente_como_verdadeiro() {
        var legacy = new DictionaryTermDocument("language:java", "language", "java", "Java", null, null, List.of("java"));

        assertTrue(legacy.toDomain().active());
    }

    @Test
    void mantem_active_falso_como_valor() {
        var inactive = new DictionaryTerm(DictionaryCategory.LANGUAGE, "java", "Java", List.of(), false);

        var document = DictionaryTermDocument.fromDomain(inactive);

        assertEquals(false, document.active());
        assertEquals(inactive, document.toDomain());
    }
}
