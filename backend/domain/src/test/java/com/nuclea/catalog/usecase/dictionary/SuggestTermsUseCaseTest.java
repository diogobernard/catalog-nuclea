package com.nuclea.catalog.usecase.dictionary;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.nuclea.catalog.model.dictionary.DictionaryCategory;
import com.nuclea.catalog.model.dictionary.DictionaryTerm;
import com.nuclea.catalog.support.FakeDictionary;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class SuggestTermsUseCaseTest {
    private static final Set<DictionaryCategory> TECHNOLOGY = Set.of(DictionaryCategory.TECHNOLOGY);

    private final DictionaryTerm postgres = term("postgres", "PostgreSQL");
    private final DictionaryTerm postgis = term("postgis", "PostGIS");
    private final SuggestTermsUseCase useCase =
        new SuggestTermsUseCase(FakeDictionary.of(postgres, postgis, term("kafka", "Kafka")));

    @Test
    void sugere_pelo_prefixo_em_ordem_de_chave_sem_marcar_exato() {
        var suggestions = useCase.execute(new TermQuery(TECHNOLOGY, "post", 10));

        assertEquals(List.of(new TermSuggestion(postgis, false), new TermSuggestion(postgres, false)), suggestions);
    }

    @Test
    void coloca_a_correspondencia_exata_primeiro_sem_repeti_la() {
        var suggestions = useCase.execute(new TermQuery(TECHNOLOGY, "postgres", 10));

        assertEquals(List.of(new TermSuggestion(postgres, true)), suggestions);
    }

    @Test
    void reconhece_variacao_com_sufixo_como_exata() {
        var suggestions = useCase.execute(new TermQuery(TECHNOLOGY, "postgresDB", 10));

        assertEquals(List.of(new TermSuggestion(postgres, true)), suggestions);
    }

    @Test
    void mantem_o_exato_primeiro_e_completa_com_os_demais() {
        var extended = term("postgres-extra", "Postgres Extra");
        var withExtra = new SuggestTermsUseCase(FakeDictionary.of(postgres, extended));

        var suggestions = withExtra.execute(new TermQuery(TECHNOLOGY, "postgres", 10));

        assertEquals(List.of(new TermSuggestion(postgres, true), new TermSuggestion(extended, false)), suggestions);
    }

    @Test
    void respeita_o_limite_mantendo_o_exato() {
        var suggestions = useCase.execute(new TermQuery(TECHNOLOGY, "PostGIS", 1));

        assertEquals(List.of(new TermSuggestion(postgis, true)), suggestions);
    }

    @Test
    void nao_sugere_termos_de_outra_categoria() {
        var suggestions = useCase.execute(new TermQuery(Set.of(DictionaryCategory.LANGUAGE), "post", 10));

        assertEquals(List.of(), suggestions);
    }

    private static DictionaryTerm term(String key, String label) {
        return DictionaryTerm.newTerm(DictionaryCategory.TECHNOLOGY, key, label);
    }
}
