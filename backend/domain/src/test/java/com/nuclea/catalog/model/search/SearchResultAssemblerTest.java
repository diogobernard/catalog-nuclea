package com.nuclea.catalog.model.search;

import static com.nuclea.catalog.support.Fixtures.APPLICATION;
import static com.nuclea.catalog.support.Fixtures.DATABASE;
import static com.nuclea.catalog.support.Fixtures.aDatabase;
import static com.nuclea.catalog.support.Fixtures.aPerson;
import static com.nuclea.catalog.support.Fixtures.anApplication;
import static com.nuclea.catalog.support.Fixtures.chosen;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nuclea.catalog.model.graph.TechnologyVersion;
import com.nuclea.catalog.model.graph.VersionSource;
import java.util.List;
import org.junit.jupiter.api.Test;

class SearchResultAssemblerTest {
    private static final List<SearchCandidate> CANDIDATES = List.of(
        new SearchCandidate("sgr", true, anApplication(), chosen(APPLICATION, "2")),
        new SearchCandidate("pcr", true, anApplication(), chosen(APPLICATION, "1")),
        new SearchCandidate(null, true, anApplication(), null),
        new SearchCandidate("pcr", true, aDatabase(), null),
        new SearchCandidate("velho", false, anApplication(), chosen(APPLICATION, "1")));

    private static SearchFilters filters(String product, String component, String technology, String version) {
        return new SearchFilters(product, component, technology, version, false);
    }

    private static List<String> keys(SearchResult result) {
        return result.items().stream().map(item -> item.product() + "/" + item.component()).toList();
    }

    @Test
    void atlante_na_versao_1_so_traz_os_produtos_que_escolheram_a_1() {
        SearchResult result = SearchResultAssembler.assemble(filters(null, null, "atlante", "1"), CANDIDATES);

        assertEquals(List.of("pcr/" + APPLICATION), keys(result));
        assertEquals(
            List.of(new TechnologyVersion("atlante", "1", VersionSource.CHOSEN_IN_PRODUCT)),
            result.items().getFirst().technologies());
    }

    @Test
    void jboss_fixo_vem_de_todos_os_produtos_com_a_origem_no_componente() {
        SearchResult result = SearchResultAssembler.assemble(filters(null, null, "jboss", null), CANDIDATES);

        assertEquals(List.of("pcr/" + APPLICATION, "sgr/" + APPLICATION, "null/" + APPLICATION), keys(result));
        assertEquals(
            List.of(new TechnologyVersion("jboss", "8", VersionSource.FIXED_IN_COMPONENT)),
            result.items().getFirst().technologies());
    }

    @Test
    void versao_fixa_diferente_da_filtrada_nao_corresponde() {
        assertTrue(SearchResultAssembler.assemble(filters(null, null, "jboss", "9"), CANDIDATES).items().isEmpty());
    }

    @Test
    void filtros_combinados_restringem_o_resultado() {
        assertEquals(
            List.of("pcr/" + APPLICATION),
            keys(SearchResultAssembler.assemble(filters("pcr", APPLICATION, "atlante", "1"), CANDIDATES)));
        assertTrue(SearchResultAssembler.assemble(filters("sgr", APPLICATION, "atlante", "1"), CANDIDATES)
            .items().isEmpty());
    }

    @Test
    void filtro_de_componente_exclui_os_demais_componentes() {
        SearchResult result = SearchResultAssembler.assemble(filters(null, DATABASE, null, null), CANDIDATES);

        assertEquals(List.of("pcr/" + DATABASE), keys(result));
    }

    @Test
    void componente_sem_produto_aparece_sem_a_versao_variavel_e_nao_casa_com_filtro_de_versao() {
        var orphan = List.of(new SearchCandidate(null, true, anApplication(), null));

        SearchResult byName = SearchResultAssembler.assemble(filters(null, null, "atlante", null), orphan);
        SearchResult byVersion = SearchResultAssembler.assemble(filters(null, null, "atlante", "1"), orphan);

        assertEquals(
            List.of(new TechnologyVersion("atlante", null, VersionSource.CHOSEN_IN_PRODUCT)),
            byName.items().getFirst().technologies());
        assertTrue(byVersion.items().isEmpty());
    }

    @Test
    void produto_desativado_fica_fora_por_padrao_e_entra_quando_pedido() {
        var withInactive = new SearchFilters(null, null, "atlante", "1", true);

        assertEquals(List.of("pcr/" + APPLICATION, "velho/" + APPLICATION),
            keys(SearchResultAssembler.assemble(withInactive, CANDIDATES)));
        assertEquals(List.of("pcr/" + APPLICATION),
            keys(SearchResultAssembler.assemble(filters(null, null, "atlante", "1"), CANDIDATES)));
    }

    @Test
    void sem_filtro_de_tecnologia_traz_todas_e_elemento_externo_fica_sem_tecnologias() {
        var candidates = List.of(
            new SearchCandidate("pcr", true, aPerson(), null),
            new SearchCandidate("pcr", true, anApplication(), chosen(APPLICATION, "1")));

        SearchResult result = SearchResultAssembler.assemble(filters(null, null, null, null), candidates);

        assertEquals("cliente", result.items().get(0).component());
        assertTrue(result.items().get(0).technologies().isEmpty());
        assertEquals(
            List.of("java", "jboss", "atlante"),
            result.items().get(1).technologies().stream().map(TechnologyVersion::name).toList());
    }
}
