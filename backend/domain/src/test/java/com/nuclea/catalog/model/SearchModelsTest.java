package com.nuclea.catalog.model;

import static com.nuclea.catalog.support.Fixtures.APPLICATION;
import static com.nuclea.catalog.support.Fixtures.anApplication;
import static com.nuclea.catalog.support.Fixtures.chosen;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.nuclea.catalog.model.search.SearchCandidate;
import com.nuclea.catalog.model.search.SearchFilters;
import org.junit.jupiter.api.Test;

class SearchModelsTest {
    @Test
    void filtros_ausentes_ficam_nulos() {
        var filters = new SearchFilters(null, null, "atlante", "1", false);

        assertNull(filters.product());
        assertEquals("atlante", filters.technology());
    }

    @Test
    void candidato_sem_produto_representa_componente_fora_de_sistemas() {
        var orphan = new SearchCandidate(null, true, anApplication(), null);
        var used = new SearchCandidate("pcr", true, anApplication(), chosen(APPLICATION, "1"));

        assertNull(orphan.systemItem());
        assertEquals("pcr", used.product());
    }
}
