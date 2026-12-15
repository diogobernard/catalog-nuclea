package com.nuclea.catalog.model.dictionary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class DictionaryKeyTest {
    @ParameterizedTest
    @CsvSource({"Spring Boot, spring-boot", "'  Cartões & Débito ', cartoes-debito", "Node.js 22, node-js-22"})
    void deriva_a_chave_do_rotulo(String label, String key) {
        assertEquals(key, DictionaryKey.fromLabel(label));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "---", "!!"})
    void recusa_derivacao_vazia(String label) {
        assertThrows(IllegalArgumentException.class, () -> DictionaryKey.fromLabel(label));
    }

    @ParameterizedTest
    @ValueSource(strings = {"C++", "C#", "F#", "Notes+"})
    void recusa_derivacao_de_rotulo_com_simbolo_que_distingue_o_nome(String label) {
        var erro = assertThrows(IllegalArgumentException.class, () -> DictionaryKey.fromLabel(label));

        assertTrue(erro.getMessage().contains("Informe a chave"));
    }

    @Test
    void valida_o_formato_da_chave() {
        assertTrue(DictionaryKey.isValid("spring-boot-3"));
        assertFalse(DictionaryKey.isValid("Postgres"));
        assertFalse(DictionaryKey.isValid(null));
        assertEquals("db2", DictionaryKey.requireValid("db2"));
        assertThrows(IllegalArgumentException.class, () -> DictionaryKey.requireValid("a b"));
    }
}
