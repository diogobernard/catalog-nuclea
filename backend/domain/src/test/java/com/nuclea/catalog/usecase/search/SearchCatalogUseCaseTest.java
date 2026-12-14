package com.nuclea.catalog.usecase.search;

import static com.nuclea.catalog.support.CatalogFixtures.technology;
import static com.nuclea.catalog.support.Fixtures.APPLICATION;
import static com.nuclea.catalog.support.Fixtures.anApplication;
import static com.nuclea.catalog.support.Fixtures.chosen;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nuclea.catalog.model.dictionary.DictionaryCategory;
import com.nuclea.catalog.model.search.SearchCandidate;
import com.nuclea.catalog.model.search.SearchFilters;
import com.nuclea.catalog.model.search.SearchResult;
import com.nuclea.catalog.support.InMemoryCatalog;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SearchCatalogUseCaseTest {
    private final InMemoryCatalog catalog = new InMemoryCatalog();
    private SearchCatalogUseCase useCase;

    @BeforeEach
    void setUp() {
        catalog.terms.add(technology(DictionaryCategory.FRAMEWORK, "atlante"));
        catalog.terms.add(technology(DictionaryCategory.TECHNOLOGY, "postgres"));
        catalog.candidates = List.of(new SearchCandidate("pcr", true, anApplication(), chosen(APPLICATION, "1")));
        useCase = new SearchCatalogUseCase(catalog.dictionaryGateway(), catalog.searchGateway());
    }

    @Test
    void resolve_a_tecnologia_no_dicionario_antes_de_consultar_os_candidatos() {
        SearchResult result = useCase.execute(new SearchFilters(null, null, "Atlante", "1", false));

        assertEquals(1, result.items().size());
        assertEquals("atlante", catalog.candidateQueries.getFirst().technology());
    }

    @Test
    void resolve_a_variacao_com_sufixo_comum() {
        useCase.execute(new SearchFilters(null, null, "postgresDB", null, false));

        assertEquals("postgres", catalog.candidateQueries.getFirst().technology());
    }

    @Test
    void tecnologia_sem_termo_devolve_vazio_sem_consultar_candidatos() {
        SearchResult result = useCase.execute(new SearchFilters(null, null, "cobol", null, false));

        assertTrue(result.items().isEmpty());
        assertTrue(catalog.candidateQueries.isEmpty());
    }

    @Test
    void recusa_versao_sem_tecnologia() {
        var error = assertThrows(IllegalArgumentException.class,
            () -> useCase.execute(new SearchFilters(null, null, null, "1", false)));

        assertEquals("Informe a tecnologia (technology) para filtrar por versão", error.getMessage());
        assertTrue(catalog.candidateQueries.isEmpty());
    }

    @Test
    void sem_tecnologia_consulta_os_candidatos_com_os_filtros_recebidos() {
        var filters = new SearchFilters("pcr", null, null, null, false);

        SearchResult result = useCase.execute(filters);

        assertEquals(List.of(filters), catalog.candidateQueries);
        assertEquals(1, result.items().size());
    }
}
