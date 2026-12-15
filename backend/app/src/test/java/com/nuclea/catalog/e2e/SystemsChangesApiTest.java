package com.nuclea.catalog.e2e;

import static com.nuclea.catalog.e2e.CatalogFixtures.chosen;
import static com.nuclea.catalog.e2e.CatalogFixtures.plain;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.nuclea.catalog.e2e.CatalogFixtures.Link;
import java.util.List;
import org.junit.jupiter.api.Test;

class SystemsChangesApiTest extends E2ETest {
    private static final String COMPONENTS = "{\"components\": [%s]}";

    @Test
    void grava_a_lista_completa_com_um_componente_a_mais_um_a_menos_e_uma_versao_alterada() {
        String product = catalog.product(unique("pcr"));
        String kept = catalog.connector(unique("connector"));
        String changed = catalog.connector(unique("connector"));
        String removed = catalog.database(unique("db-firp"));
        String added = catalog.queue(unique("queue-firp"));
        catalog.createdSystem(product, chosen(kept, "3", "2"), chosen(changed, "3", "1"), plain(removed));

        String list = String.join(",", chosen(kept, "3", "2"), chosen(changed, "5", "1"), plain(added));
        ApiResponse patched = api.patch("/systems/" + product, COMPONENTS.formatted(list));

        assertEquals(200, patched.status());
        assertEquals(List.of(kept, changed, added).stream().sorted().toList(), components(patched));
        assertEquals("3", version(patched, kept));
        assertEquals("5", version(patched, changed));
        assertEquals(patched.body(), api.get("/systems/" + product).body());
        stored.storedWellFormedWhere("systems", "product", product);
    }

    @Test
    void patch_com_a_mesma_lista_responde_200_sem_mudar_o_sistema() {
        String product = catalog.product(unique("pcr"));
        String connector = catalog.connector(unique("connector"));
        catalog.createdSystem(product, chosen(connector, "3", "2"));
        ApiResponse before = api.get("/systems/" + product);

        ApiResponse patched = api.patch("/systems/" + product, COMPONENTS.formatted(chosen(connector, "3", "2")));

        assertEquals(200, patched.status());
        assertEquals(before.body(), patched.body());
    }

    @Test
    void recusa_componente_repetido_na_lista() {
        String product = catalog.product(unique("pcr"));
        String database = catalog.database(unique("db-firp"));
        catalog.createdSystem(product, plain(database));

        ApiResponse refused = api.patch("/systems/" + product, COMPONENTS.formatted(plain(database) + "," + plain(database)));

        assertEquals(422, refused.status());
        assertEquals("duplicate-system-component", refused.code());
        assertEquals(database, refused.text("/components/0"));
    }

    @Test
    void recusa_a_retirada_de_componente_com_integracoes_no_produto() {
        String product = catalog.product(unique("pcr"));
        String connector = catalog.connector(unique("connector"));
        String database = catalog.database(unique("db-firp"));
        catalog.createdSystem(product, chosen(connector, "3", "2"), plain(database));
        String integration = catalog.createdDatabaseIntegration(new Link(product, connector, database));

        ApiResponse refused = api.patch("/systems/" + product, COMPONENTS.formatted(chosen(connector, "3", "2")));

        assertEquals(409, refused.status());
        assertEquals("component-has-integrations", refused.code());
        assertEquals(integration, refused.text("/integrations/0/id"));
        assertEquals(2, api.get("/systems/" + product).size("/components"));
    }

    @Test
    void recusa_a_lista_com_versao_fora_das_disponiveis_sem_alterar_o_sistema() {
        String product = catalog.product(unique("pcr"));
        String connector = catalog.connector(unique("connector"));
        catalog.createdSystem(product, chosen(connector, "3", "2"));

        ApiResponse refused = api.patch("/systems/" + product, COMPONENTS.formatted(chosen(connector, "3", "9")));

        assertEquals("version-not-available", refused.code());
        assertEquals("2", api.get("/systems/" + product).text("/components/0/stack/0/version"));
    }

    @Test
    void recusa_o_patch_de_sistema_inexistente_e_de_produto_sem_sistema() {
        String product = catalog.product(unique("pcr"));

        ApiResponse noSystem = api.patch("/systems/" + product, COMPONENTS.formatted(""));
        ApiResponse noProduct = api.patch("/systems/inexistente", COMPONENTS.formatted(""));

        assertEquals("system-not-found", noSystem.code());
        assertEquals("product-not-found", noProduct.code());
        assertEquals(404, api.get("/systems/" + product).status());
    }

    private static List<String> components(ApiResponse system) {
        return system.body().findValuesAsString("component").stream().sorted().toList();
    }

    private static String version(ApiResponse system, String component) {
        for (int index = 0; index < system.size("/components"); index++) {
            if (component.equals(system.text("/components/" + index + "/component"))) {
                return system.text("/components/" + index + "/version");
            }
        }
        throw new IllegalStateException("Componente ausente do sistema: " + component);
    }
}
