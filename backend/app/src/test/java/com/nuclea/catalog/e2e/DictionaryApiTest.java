package com.nuclea.catalog.e2e;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.bson.Document;
import org.junit.jupiter.api.Test;

class DictionaryApiTest extends E2ETest {
    private static final String DATABASE = """
        {"name": "%s", "type": "database", "info": {"technology": "%s", "kind": "relational", "version": "16"}}""";

    @Test
    void sugere_postgres_pelo_prefixo_na_categoria() {
        ApiResponse suggestions = api.get("/dictionary/suggestions?category=technology&prefix=post");
        ApiResponse otherCategory = api.get("/dictionary/suggestions?category=language&prefix=post");

        assertEquals(200, suggestions.status());
        assertEquals("technology:postgres", suggestions.text("/0/id"));
        assertEquals(0, otherCategory.body().size());
    }

    @Test
    void grava_as_variacoes_como_postgres_e_as_registra_como_sinonimos() {
        for (String variation : List.of("postgresDB", "postgres DB", "POSTGRES")) {
            ApiResponse created = api.post("/components", DATABASE.formatted(unique("db"), variation));
            assertEquals(201, created.status());
            assertEquals("postgres", created.text("/info/technology"));
        }

        ApiResponse term = api.get("/dictionary/terms/technology:postgres");

        assertTrue(term.texts("/synonyms").containsAll(List.of("postgresDB", "postgres DB", "POSTGRES")));
        assertEquals(1, api.get("/dictionary/terms?category=technology").body().findValuesAsString("key")
            .stream().filter("postgres"::equals).count());
        Document stored = this.stored.storedWellFormed("dictionary", "technology:postgres");
        assertTrue(stored.getList("synonyms", String.class).contains("postgresDB"));
        assertTrue(stored.getList("match_keys", String.class).contains("postgres"));
    }

    @Test
    void grava_db2_como_db2_preservando_o_numero_do_nome() {
        catalog.term("technology", "DB2", "db2");

        ApiResponse created = api.post("/components", DATABASE.formatted(unique("db"), "DB2"));

        assertEquals(201, created.status());
        assertEquals("db2", created.text("/info/technology"));
    }

    @Test
    void nao_associa_postgis_a_postgres_e_recusa_o_valor_sem_termo() {
        ApiResponse refused = api.post("/components", DATABASE.formatted(unique("db"), "postgis"));

        assertEquals(422, refused.status());
        assertEquals("unknown-term", refused.code());
        assertEquals("postgis", refused.text("/value"));
        assertEquals(List.of(), api.get("/dictionary/terms/technology:postgres").texts("/synonyms"));
    }

    @Test
    void cria_termo_novo_por_postgis_sem_unir_ao_postgres_e_passa_a_sugeri_lo() {
        ApiResponse created = api.post("/dictionary/terms", "{\"category\": \"technology\", \"label\": \"PostGIS\"}");

        ApiResponse suggestions = api.get("/dictionary/suggestions?category=technology&prefix=postg");

        assertEquals(201, created.status());
        assertEquals("/dictionary/terms/technology:postgis", created.location());
        assertEquals(List.of("technology:postgis", "technology:postgres"),
            suggestions.body().findValuesAsString("id").stream().sorted().toList());
    }

    @Test
    void devolve_o_termo_existente_quando_o_rotulo_e_uma_variacao() {
        ApiResponse matched = api.post("/dictionary/terms", "{\"category\": \"technology\", \"label\": \"postgresDB\"}");

        assertEquals(200, matched.status());
        assertEquals("technology:postgres", matched.text("/id"));
        assertTrue(matched.texts("/synonyms").contains("postgresDB"));
    }

    @Test
    void marca_a_sugestao_exata_quando_o_texto_e_uma_variacao() {
        ApiResponse suggestions = api.get("/dictionary/suggestions?category=technology&prefix=POSTGRES");

        assertEquals("technology:postgres", suggestions.text("/0/id"));
        assertEquals(true, suggestions.body().path(0).path("exact").asBoolean());
    }

    @Test
    void recusa_categoria_invalida_e_termo_inexistente() {
        ApiResponse invalid = api.get("/dictionary/suggestions?category=cor&prefix=a");
        ApiResponse missing = api.get("/dictionary/terms/technology:cobol");

        assertEquals(400, invalid.status());
        assertEquals("invalid-request", invalid.code());
        assertEquals(404, missing.status());
        assertEquals("term-not-found", missing.code());
    }
}
