package com.nuclea.catalog.model.dictionary;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TermNormalizerTest {
    @ParameterizedTest(name = "{0} vira {1} e {2}")
    @CsvSource({
        "postgresDB,   postgresdb, postgres",
        "'postgres DB', postgresdb, postgres",
        "POSTGRES,     postgres,   postgres",
        "DB2,          db2,        db2",
        "log4j,        log4j,      log4j",
        "Node.js,      nodejs,     nodejs",
        "spring-boot,  springboot, springboot",
        "oracleDatabase, oracledatabase, oracle",
        "db,           db,         db",
        "database,     database,   database",
    })
    void calcula_as_formas_de_comparacao(String typed, String compact, String withoutSuffix) {
        var forms = TermNormalizer.comparisonForms(typed);

        assertEquals(new ComparisonForms(compact, withoutSuffix), forms);
    }

    @Test
    void reune_as_formas_da_chave_do_rotulo_e_dos_sinonimos() {
        var term = new DictionaryTerm(DictionaryCategory.TECHNOLOGY, "postgres", "PostgreSQL", List.of("postgresDB"), true);

        assertEquals(Set.of("postgres", "postgresql", "postgresdb"), TermNormalizer.matchKeys(term));
    }
}
