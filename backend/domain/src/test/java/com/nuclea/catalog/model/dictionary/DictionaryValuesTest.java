package com.nuclea.catalog.model.dictionary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class DictionaryValuesTest {
    @Test
    void converte_categoria_pelo_valor() {
        assertEquals(DictionaryCategory.SUB_SEGMENTATION, DictionaryCategory.fromValue("sub-segmentation"));
        assertThrows(IllegalArgumentException.class, () -> DictionaryCategory.fromValue("x"));
    }

    @Test
    void framework_e_technology_compartilham_o_espaco_de_chaves() {
        var shared = Set.of(DictionaryCategory.FRAMEWORK, DictionaryCategory.TECHNOLOGY);

        assertEquals(shared, DictionaryCategory.FRAMEWORK.keySpace());
        assertEquals(shared, DictionaryCategory.TECHNOLOGY.keySpace());
        assertEquals(Set.of(DictionaryCategory.PROTOCOL), DictionaryCategory.PROTOCOL.keySpace());
    }

    @Test
    void prefixo_usa_a_forma_compacta() {
        assertEquals("postgresdb", MatchPrefix.of("Postgres DB").value());
    }

    @Test
    void recusa_sinonimo_em_branco() {
        assertThrows(IllegalArgumentException.class, () -> new Synonym(" "));
    }

    @Test
    void resolucao_devolve_a_chave_do_termo() {
        var value = new ControlledValue("info.technology", Set.of(DictionaryCategory.TECHNOLOGY), "POSTGRES");
        var term = DictionaryTerm.newTerm(DictionaryCategory.TECHNOLOGY, "postgres", "PostgreSQL");

        assertEquals("postgres", new Resolution(Map.of(value, term), java.util.List.of()).keyOf(value));
    }
}
