package com.nuclea.catalog.e2e;

import static com.nuclea.catalog.e2e.CatalogFixtures.chosen;
import static com.nuclea.catalog.e2e.CatalogFixtures.plain;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SearchApiTest extends E2ETest {
    private String pcr;
    private String sgr;
    private String connector;
    private String database;

    @BeforeEach
    void registerProducts() {
        pcr = catalog.product(unique("pcr"));
        sgr = catalog.product(unique("sgr"));
        connector = catalog.connector(unique("connector"));
        database = catalog.database(unique("db-firp"));
        catalog.createdSystem(pcr, chosen(connector, "3", "1"), plain(database));
        catalog.createdSystem(sgr, chosen(connector, "3", "2"));
    }

    @Test
    void atlante_na_versao_1_devolve_so_o_produto_que_escolheu_a_versao_1() {
        ApiResponse result = api.get("/search?technology=atlante&version=1");

        assertEquals(200, result.status());
        assertEquals(List.of(pcr), result.body().findValuesAsString("product"));
        assertEquals("atlante", result.text("/items/0/technologies/0/name"));
        assertEquals("1", result.text("/items/0/technologies/0/version"));
        assertEquals("product", result.text("/items/0/technologies/0/source"));
    }

    @Test
    void jboss_devolve_os_dois_produtos_com_a_versao_fixa_no_componente() {
        ApiResponse result = api.get("/search?technology=jboss");

        assertEquals(List.of(pcr, sgr).stream().sorted().toList(), result.body().findValuesAsString("product"));
        assertEquals("8", result.text("/items/0/technologies/0/version"));
        assertEquals("component", result.text("/items/0/technologies/0/source"));
    }

    @Test
    void filtros_combinados_restringem_o_resultado() {
        ApiResponse byProduct = api.get("/search?technology=jboss&product=" + sgr);
        ApiResponse byComponent = api.get("/search?component=" + database);
        ApiResponse mismatch = api.get("/search?technology=atlante&version=1&product=" + sgr);

        assertEquals(List.of(sgr), byProduct.body().findValuesAsString("product"));
        assertEquals(List.of(database), byComponent.body().findValuesAsString("component"));
        assertFalse(mismatch.has("/items"));
    }

    @Test
    void devolve_objeto_vazio_sem_correspondencia_e_recusa_versao_sem_tecnologia() {
        ApiResponse none = api.get("/search?technology=cobol");
        ApiResponse invalid = api.get("/search?version=1");

        assertEquals(200, none.status());
        assertEquals(0, none.body().size());
        assertEquals(400, invalid.status());
        assertEquals("invalid-request", invalid.code());
    }

    @Test
    void pagina_em_dez_itens_sem_repetir_o_componente() {
        for (int index = 0; index < 9; index++) {
            String product = catalog.product(unique("prod"));
            catalog.createdSystem(product, chosen(connector, "3", "1"));
        }
        String path = "/search?technology=jboss&component=" + connector + "&page=";
        var first = api.get(path + "1");
        var last = api.get(path + "2&include_inactive=true");

        assertEquals(10, first.size("/items"));
        assertEquals(true, first.body().at("/has_next").asBoolean());
        assertEquals(List.of(sgr), last.body().findValuesAsString("product"));
        assertEquals(false, last.body().at("/has_next").asBoolean());
        assertEquals(400, api.get(path + "0").status());
    }
}
