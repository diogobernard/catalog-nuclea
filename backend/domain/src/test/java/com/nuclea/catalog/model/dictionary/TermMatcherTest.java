package com.nuclea.catalog.model.dictionary;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TermMatcherTest {
    private final DictionaryTerm postgres = new DictionaryTerm(
        DictionaryCategory.TECHNOLOGY, "postgres", "PostgreSQL", List.of("pg"), true);
    private final DictionaryTerm db2 = DictionaryTerm.newTerm(DictionaryCategory.TECHNOLOGY, "db2", "DB2");
    private final TermMatcher matcher = new TermMatcher(List.of(postgres, db2));

    @ParameterizedTest(name = "{0} corresponde a {1}")
    @CsvSource({"postgresDB, postgres", "'postgres DB', postgres", "POSTGRES, postgres", "PostgreSQL, postgres", "PG, postgres", "DB2, db2"})
    void reconhece_variacoes_de_um_termo_existente(String typed, String key) {
        assertEquals(Optional.of(key), matcher.match(typed).map(DictionaryTerm::key));
    }

    @Test
    void nao_associa_termo_apenas_parecido() {
        assertEquals(Optional.empty(), matcher.match("postgis"));
    }
}
