package com.nuclea.catalog.e2e;

import static com.nuclea.catalog.e2e.JsonAssertions.assertSameExcept;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.bson.Document;
import org.junit.jupiter.api.Test;

class ComponentsApiTest extends E2ETest {
    private static final String FULL_STACK = """
        {"info": {"stack": [{"name": "jboss", "version": "8"},
                            {"name": "atlante", "available_versions": ["1", "2", "3", "4"]}]}}""";

    @Test
    void grava_e_devolve_a_aplicacao_com_as_duas_formas_de_item_de_stack() {
        String name = catalog.connector(unique("connector"));

        ApiResponse found = api.get("/components/" + name);

        assertEquals(name, found.text("/name"));
        assertEquals("8", found.text("/info/language/version"));
        assertEquals("8", found.text("/info/stack/0/version"));
        assertFalse(found.has("/info/stack/0/available_versions"));
        assertEquals(List.of("1", "2", "3"), found.texts("/info/stack/1/available_versions"));
        assertFalse(found.has("/info/stack/1/version"));
    }

    @Test
    void grava_banco_e_fila_com_tecnologia_subtipo_e_versao() {
        String database = catalog.database(unique("db-firp"));
        String queue = catalog.queue(unique("queue-firp"));

        ApiResponse db = api.get("/components/" + database);
        ApiResponse mq = api.get("/components/" + queue);

        assertEquals("postgres", db.text("/info/technology"));
        assertEquals("relational", db.text("/info/kind"));
        assertEquals("16", db.text("/info/version"));
        assertEquals("rabbitmq", mq.text("/info/technology"));
        assertEquals("queue", mq.text("/info/kind"));
    }

    @Test
    void expoe_o_id_como_name_e_grava_o_documento_em_snake_case_sem_campos_vazios() {
        String name = catalog.connector(unique("connector"));

        Document document = stored.storedWellFormed("components", name);

        assertEquals(name, document.get("_id"));
        assertFalse(document.containsKey("name"));
        assertTrue(document.toJson().contains("available_versions"));
    }

    @Test
    void recusa_nome_ja_em_uso_e_componente_inexistente() {
        String name = catalog.database(unique("db-firp"));

        ApiResponse repeated = api.post("/components", """
            {"name": "%s", "type": "external", "info": {"kind": "system"}}""".formatted(name));
        ApiResponse missing = api.get("/components/inexistente");

        assertEquals(409, repeated.status());
        assertEquals("component-name-in-use", repeated.code());
        assertEquals(404, missing.status());
        assertEquals("component-not-found", missing.code());
    }

    @Test
    void altera_so_a_descricao() {
        String name = catalog.database(unique("db-firp"));
        ApiResponse before = api.get("/components/" + name);

        ApiResponse patched = api.patch("/components/" + name, "{\"description\": \"Base do FIRP\"}");
        ApiResponse after = api.get("/components/" + name);

        assertEquals(200, patched.status());
        assertEquals("Base do FIRP", after.text("/description"));
        assertSameExcept(before.body(), after.body(), "/description");
    }

    @Test
    void altera_so_a_versao_da_linguagem_e_preserva_o_restante_do_documento() {
        String name = catalog.connector(unique("connector"));
        ApiResponse before = api.get("/components/" + name);

        ApiResponse patched = api.patch("/components/" + name, "{\"info\": {\"language\": {\"version\": \"11\"}}}");
        ApiResponse after = api.get("/components/" + name);

        assertEquals(200, patched.status());
        assertEquals("11", after.text("/info/language/version"));
        assertEquals("java", after.text("/info/language/name"));
        assertSameExcept(before.body(), after.body(), "/info/language/version");
        assertEquals("11", ((Document) stored.stored("components", name).get("info", Document.class)
            .get("language")).getString("version"));
    }

    @Test
    void grava_a_stack_completa_com_uma_versao_a_mais_no_atlante() {
        String name = catalog.connector(unique("connector"));
        ApiResponse before = api.get("/components/" + name);

        ApiResponse patched = api.patch("/components/" + name, FULL_STACK);
        ApiResponse after = api.get("/components/" + name);

        assertEquals(200, patched.status());
        assertEquals(List.of("1", "2", "3", "4"), after.texts("/info/stack/1/available_versions"));
        assertSameExcept(before.body(), after.body(), "/info/stack");
        stored.storedWellFormed("components", name);
    }

    @Test
    void remove_a_descricao_com_null_da_resposta_e_do_documento() {
        String name = catalog.database(unique("db-firp"));

        ApiResponse patched = api.patch("/components/" + name, "{\"description\": null}");

        assertEquals(200, patched.status());
        assertFalse(patched.has("/description"));
        assertFalse(api.get("/components/" + name).has("/description"));
        assertFalse(stored.storedWellFormed("components", name).containsKey("description"));
    }
}
