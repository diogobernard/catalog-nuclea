package com.nuclea.catalog.entrypoint.model.search;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nuclea.catalog.entrypoint.model.TechnologyVersionResponse;
import com.nuclea.catalog.model.component.ComponentType;
import com.nuclea.catalog.model.graph.TechnologyVersion;
import com.nuclea.catalog.model.graph.VersionSource;
import com.nuclea.catalog.model.search.SearchFilters;
import com.nuclea.catalog.model.search.SearchResult;
import com.nuclea.catalog.model.search.SearchResultItem;
import java.util.List;
import org.junit.jupiter.api.Test;

class SearchModelTest {
    @Test
    void request_converte_os_filtros_e_inclui_desativados_quando_pedido() {
        var request = new SearchRequest("pcr", "connector-cd-plugin", "atlante", "1", true, null);

        assertEquals(new SearchFilters("pcr", "connector-cd-plugin", "atlante", "1", true), request.toDomain());
    }

    @Test
    void request_sem_include_inactive_nao_inclui_desativados() {
        assertFalse(new SearchRequest(null, null, null, null, null, null).toDomain().includeInactive());
    }

    @Test
    void response_converte_item_com_a_origem_da_versao() {
        var item = new SearchResultItem("pcr", "connector-cd-plugin", ComponentType.APPLICATION,
            List.of(new TechnologyVersion("atlante", "1", VersionSource.CHOSEN_IN_PRODUCT)));

        var response = SearchResponse.fromDomain(new SearchResult(List.of(item)));

        assertEquals(
            List.of(new SearchItemResponse("pcr", "connector-cd-plugin", "application",
                List.of(new TechnologyVersionResponse("atlante", "1", "product")))),
            response.items());
    }

    @Test
    void response_preserva_produto_e_versao_ausentes() {
        var item = new SearchResultItem(null, "atl.client.batch.01", ComponentType.APPLICATION,
            List.of(new TechnologyVersion("atlante", null, VersionSource.CHOSEN_IN_PRODUCT)));

        var response = SearchResponse.fromDomain(new SearchResult(List.of(item)));

        assertNull(response.items().get(0).product());
        assertNull(response.items().get(0).technologies().get(0).version());
    }

    @Test
    void response_sem_correspondencia_tem_lista_vazia() {
        assertTrue(SearchResponse.fromDomain(SearchResult.empty()).items().isEmpty());
    }
}
