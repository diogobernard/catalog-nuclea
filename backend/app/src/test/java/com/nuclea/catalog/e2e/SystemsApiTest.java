package com.nuclea.catalog.e2e;

import static com.nuclea.catalog.e2e.CatalogFixtures.chosen;
import static com.nuclea.catalog.e2e.CatalogFixtures.plain;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.List;
import org.junit.jupiter.api.Test;

class SystemsApiTest extends E2ETest {
    @Test
    void cria_o_sistema_com_location_e_o_consulta_sem_pendencias() {
        String product = catalog.product(unique("pcr"));
        String connector = catalog.connector(unique("connector"));
        String database = catalog.database(unique("db-firp"));

        ApiResponse created = catalog.system(product, chosen(connector, "3", "2"), plain(database));
        ApiResponse found = api.get("/systems/" + product);

        assertEquals(201, created.status());
        assertEquals("/systems/" + product, created.location());
        assertEquals("2", found.text("/components/0/stack/0/version"));
        assertFalse(found.has("/pending_choices"));
        stored.storedWellFormedWhere("systems", "product", product);
    }

    @Test
    void recusa_o_segundo_sistema_do_produto() {
        String product = catalog.product(unique("pcr"));
        String database = catalog.database(unique("db-firp"));
        catalog.createdSystem(product, plain(database));

        ApiResponse second = catalog.system(product, plain(database));

        assertEquals(409, second.status());
        assertEquals("system-already-exists", second.code());
    }

    @Test
    void aceita_so_um_sistema_entre_criacoes_simultaneas_do_mesmo_produto() {
        String product = catalog.product(unique("pcr"));

        List<Integer> statuses = Concurrently.statuses(() -> catalog.system(product), 4);

        assertEquals(List.of(201, 409, 409, 409), statuses);
    }

    @Test
    void recusa_versao_fora_das_disponiveis_informando_as_disponiveis() {
        String product = catalog.product(unique("pcr"));
        String connector = catalog.connector(unique("connector"));

        ApiResponse refused = catalog.system(product, chosen(connector, "3", "4"));

        assertEquals(422, refused.status());
        assertEquals("version-not-available", refused.code());
        assertEquals(List.of("1", "2", "3"), refused.texts("/available_versions"));
        assertEquals("4", refused.text("/version"));
    }

    @Test
    void recusa_item_variavel_sem_escolha_indicando_a_pendencia() {
        String product = catalog.product(unique("pcr"));
        String connector = catalog.connector(unique("connector"));

        ApiResponse refused = catalog.system(product, plain(connector));

        assertEquals(422, refused.status());
        assertEquals("missing-version-choice", refused.code());
        assertEquals(connector, refused.text("/pending/0/component"));
        assertEquals("atlante", refused.text("/pending/0/technology"));
    }

    @Test
    void recusa_componente_inexistente_e_produto_inexistente() {
        String product = catalog.product(unique("pcr"));

        ApiResponse component = catalog.system(product, plain("nao-cadastrado"));
        ApiResponse unknown = catalog.system("sem-produto", plain("nao-cadastrado"));

        assertEquals("unknown-components", component.code());
        assertEquals("nao-cadastrado", component.text("/components/0"));
        assertEquals(422, unknown.status());
        assertEquals("unknown-product", unknown.code());
    }

    @Test
    void mantem_a_versao_escolhida_de_cada_produto_para_o_mesmo_componente() {
        String connector = catalog.connector(unique("connector"));
        String first = catalog.createdSystem(catalog.product(unique("pcr")), chosen(connector, "3", "1"));
        String second = catalog.createdSystem(catalog.product(unique("sgr")), chosen(connector, "4", "2"));

        ApiResponse firstSystem = api.get("/systems/" + first);
        ApiResponse secondSystem = api.get("/systems/" + second);

        assertEquals("1", firstSystem.text("/components/0/stack/0/version"));
        assertEquals("2", secondSystem.text("/components/0/stack/0/version"));
        assertEquals("3", firstSystem.text("/components/0/version"));
        assertEquals("4", secondSystem.text("/components/0/version"));
    }
}
