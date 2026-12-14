package com.nuclea.catalog.entrypoint.model.dictionary;

import static com.nuclea.catalog.support.EntrypointFixtures.aTerm;
import static com.nuclea.catalog.support.PatchTestSupport.json;
import static com.nuclea.catalog.support.PatchTestSupport.mapper;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.nuclea.catalog.model.dictionary.DictionaryCategory;
import com.nuclea.catalog.model.dictionary.DictionaryTerm;
import com.nuclea.catalog.usecase.dictionary.NewTerm;
import com.nuclea.catalog.usecase.dictionary.TermSuggestion;
import java.util.List;
import org.junit.jupiter.api.Test;

class TermDtoTest {
    @Test
    void request_deriva_a_chave_do_rotulo_quando_ela_nao_vem() {
        NewTerm term = new TermRequest("technology", null, "Spring Boot").toDomain();

        assertEquals(new NewTerm(DictionaryCategory.TECHNOLOGY, "spring-boot", "Spring Boot"), term);
    }

    @Test
    void request_usa_a_chave_informada() {
        NewTerm term = new TermRequest("framework", "spring", "Spring Boot").toDomain();

        assertEquals("spring", term.key());
    }

    @Test
    void request_recusa_categoria_invalida() {
        assertThrows(IllegalArgumentException.class, () -> new TermRequest("cor", null, "Azul").toDomain());
    }

    @Test
    void request_recusa_rotulo_sem_chave_derivavel() {
        assertThrows(IllegalArgumentException.class, () -> new TermRequest("language", null, "+++").toDomain());
    }

    @Test
    void response_expoe_os_sinonimos_e_nunca_as_match_keys() {
        DictionaryTerm term = aTerm().withSynonym("postgresDB");

        var tree = mapper().valueToTree(TermResponse.fromDomain(term));

        assertEquals(json("""
            {"id":"technology:postgres","category":"technology","key":"postgres","label":"PostgreSQL",
             "synonyms":["postgresDB"],"active":true}"""), tree);
    }

    @Test
    void response_omite_sinonimos_ausentes() {
        var tree = mapper().valueToTree(TermResponse.fromDomain(aTerm()));

        assertEquals(false, tree.has("synonyms"));
    }

    @Test
    void suggestion_indica_se_o_termo_e_exato() {
        var tree = mapper().valueToTree(SuggestionResponse.fromDomain(new TermSuggestion(aTerm(), true)));

        assertEquals(json("""
            {"id":"technology:postgres","category":"technology","key":"postgres","label":"PostgreSQL","exact":true}"""),
            tree);
    }

    @Test
    void suggestion_mantem_exact_falso() {
        var response = SuggestionResponse.fromDomain(new TermSuggestion(aTerm(), false));

        assertEquals(new SuggestionResponse("technology:postgres", "technology", "postgres", "PostgreSQL", false), response);
        assertEquals(List.of(), aTerm().synonyms());
    }
}
