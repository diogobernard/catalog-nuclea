package com.nuclea.catalog.usecase.dictionary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.nuclea.catalog.model.dictionary.DictionaryCategory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class NewTermTest {
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = " ")
    void deriva_a_chave_do_rotulo_quando_nao_informada(String key) {
        var term = new NewTerm(DictionaryCategory.FRAMEWORK, key, "Spring Boot");

        assertEquals("spring-boot", term.key());
    }

    @Test
    void mantem_a_chave_informada() {
        assertEquals("sb", new NewTerm(DictionaryCategory.FRAMEWORK, "sb", "Spring Boot").key());
    }

    @Test
    void recusa_chave_fora_do_formato() {
        assertThrows(IllegalArgumentException.class, () -> new NewTerm(DictionaryCategory.FRAMEWORK, "Sb!", "X"));
    }

    @Test
    void recusa_rotulo_sem_chave_derivavel() {
        assertThrows(IllegalArgumentException.class, () -> new NewTerm(DictionaryCategory.TECHNOLOGY, null, "+++"));
    }

    @Test
    void recusa_categoria_ausente_e_rotulo_em_branco() {
        assertThrows(NullPointerException.class, () -> new NewTerm(null, "x", "X"));
        assertThrows(IllegalArgumentException.class, () -> new NewTerm(DictionaryCategory.TECHNOLOGY, "x", " "));
    }
}
