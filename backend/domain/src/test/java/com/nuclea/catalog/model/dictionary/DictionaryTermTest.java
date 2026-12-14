package com.nuclea.catalog.model.dictionary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class DictionaryTermTest {
    private final DictionaryTerm term = DictionaryTerm.newTerm(DictionaryCategory.TECHNOLOGY, "postgres", "PostgreSQL");

    @Test
    void forma_o_identificador_com_categoria_e_chave() {
        assertEquals("technology:postgres", term.id());
        assertTrue(term.active());
    }

    @Test
    void reconhece_chave_rotulo_e_sinonimos_existentes() {
        var extended = term.withSynonym("postgresDB");

        assertTrue(extended.knows("postgres"));
        assertTrue(extended.knows("PostgreSQL"));
        assertTrue(extended.knows("postgresDB"));
        assertFalse(extended.knows("POSTGRES"));
        assertEquals(List.of("postgresDB"), extended.synonyms());
        assertTrue(extended.matchKeys().contains("postgresdb"));
    }

    @Test
    void trata_sinonimos_ausentes_como_lista_vazia() {
        assertEquals(List.of(), new DictionaryTerm(DictionaryCategory.PROTOCOL, "https", "HTTPS", null, true).synonyms());
    }

    @Test
    void recusa_dados_invalidos() {
        assertThrows(NullPointerException.class, () -> DictionaryTerm.newTerm(null, "a", "A"));
        assertThrows(IllegalArgumentException.class, () -> DictionaryTerm.newTerm(DictionaryCategory.PROTOCOL, "A b", "A"));
        assertThrows(IllegalArgumentException.class, () -> DictionaryTerm.newTerm(DictionaryCategory.PROTOCOL, "a", " "));
    }
}
