package com.nuclea.catalog.model;

import static com.nuclea.catalog.support.Fixtures.APPLICATION;
import static com.nuclea.catalog.support.Fixtures.anApplication;
import static com.nuclea.catalog.support.Fixtures.chosen;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

    @Test
    void filtros_informam_se_tem_tecnologia_e_versao_e_trocam_a_tecnologia_resolvida() {
        var filters = new SearchFilters(null, null, "Atlante", "1", false);
        var blank = new SearchFilters(null, null, " ", " ", false);

        assertTrue(filters.hasTechnology());
        assertTrue(filters.hasVersion());
        assertFalse(blank.hasTechnology());
        assertFalse(blank.hasVersion());
        assertEquals("atlante", filters.withTechnology("atlante").technology());
        assertEquals("1", filters.withTechnology("atlante").version());
    }
}
