package com.nuclea.catalog.e2e;

import static com.nuclea.catalog.e2e.CatalogFixtures.chosen;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.List;
import org.junit.jupiter.api.Test;

class SystemsPendingChoicesApiTest extends E2ETest {
    private static final String WITH_SPRING = """
        {"info": {"stack": [{"name": "jboss", "version": "8"},
                            {"name": "atlante", "available_versions": ["1", "2", "3"]},
                            {"name": "spring-boot", "available_versions": ["3", "4"]}]}}""";
    private static final String WITHOUT_ATLANTE_ONE = """
        {"info": {"stack": [{"name": "jboss", "version": "8"},
                            {"name": "atlante", "available_versions": ["2", "3"]}]}}""";
    private static final String ATLANTE_ONLY = """
        {"components": [{"component": "%s", "version": "3", "stack": [{"name": "atlante", "version": "2"}]}]}""";
    private static final String SPRING_CHOICE = """
        {"components": [{"component": "%s", "version": "3",
                         "stack": [{"name": "atlante", "version": "2"}, {"name": "spring-boot", "version": "%s"}]}]}""";

    @Test
    void nova_tecnologia_variavel_gera_pending_choices_exigida_no_patch_seguinte_do_sistema() {
        catalog.term("framework", "Spring Boot", "spring-boot");
        String product = catalog.product(unique("pcr"));
        String connector = catalog.connector(unique("connector"));
        catalog.createdSystem(product, chosen(connector, "3", "2"));

        ApiResponse edited = api.patch("/components/" + connector, WITH_SPRING);
        ApiResponse pending = api.get("/systems/" + product);
        ApiResponse refused = api.patch("/systems/" + product, ATLANTE_ONLY.formatted(connector));
        ApiResponse accepted = api.patch("/systems/" + product, SPRING_CHOICE.formatted(connector, "4"));

        assertEquals(200, edited.status());
        assertEquals(connector, pending.text("/pending_choices/0/component"));
        assertEquals("spring-boot", pending.text("/pending_choices/0/technology"));
        assertEquals(List.of("3", "4"), pending.texts("/pending_choices/0/available_versions"));
        assertEquals("missing-version-choice", refused.code());
        assertEquals(200, accepted.status());
        assertFalse(api.get("/systems/" + product).has("/pending_choices"));
    }

    @Test
    void recusa_remover_versao_escolhida_por_produtos_listando_os_produtos() {
        String connector = catalog.connector(unique("connector"));
        String first = catalog.createdSystem(catalog.product(unique("pcr")), chosen(connector, "3", "1"));
        String second = catalog.createdSystem(catalog.product(unique("sgr")), chosen(connector, "3", "1"));

        ApiResponse refused = api.patch("/components/" + connector, WITHOUT_ATLANTE_ONE);

        assertEquals(409, refused.status());
        assertEquals("chosen-version-in-use", refused.code());
        assertEquals("atlante", refused.text("/technology"));
        assertEquals("1", refused.text("/version"));
        assertEquals(List.of(first, second).stream().sorted().toList(), refused.texts("/products"));
        assertEquals(3, api.get("/components/" + connector).size("/info/stack/1/available_versions"));
    }

    @Test
    void remover_uma_versao_que_nenhum_produto_escolheu_e_aceito() {
        String connector = catalog.connector(unique("connector"));
        catalog.createdSystem(catalog.product(unique("pcr")), chosen(connector, "3", "2"));

        ApiResponse accepted = api.patch("/components/" + connector, WITHOUT_ATLANTE_ONE);

        assertEquals(200, accepted.status());
        assertEquals(List.of("2", "3"), accepted.texts("/info/stack/1/available_versions"));
    }
}
