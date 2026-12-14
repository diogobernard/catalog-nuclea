package com.nuclea.catalog.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class TextsTest {
    @Test
    void aceita_texto_preenchido() {
        assertEquals("pcr", Texts.requireText("pcr", "A sigla"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  "})
    void recusa_texto_ausente_ou_em_branco(String value) {
        var erro = assertThrows(IllegalArgumentException.class, () -> Texts.requireText(value, "A sigla"));

        assertEquals("A sigla é obrigatório(a) e não pode ficar em branco", erro.getMessage());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void converte_texto_vazio_em_ausente(String value) {
        assertNull(Texts.blankToNull(value));
    }

    @Test
    void preserva_texto_preenchido() {
        assertEquals("a", Texts.blankToNull("a"));
    }
}
