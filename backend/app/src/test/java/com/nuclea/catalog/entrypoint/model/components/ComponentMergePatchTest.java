package com.nuclea.catalog.entrypoint.model.components;

import static com.nuclea.catalog.support.EntrypointFixtures.aDatabase;
import static com.nuclea.catalog.support.EntrypointFixtures.anApplication;
import static com.nuclea.catalog.support.PatchTestSupport.context;
import static com.nuclea.catalog.support.PatchTestSupport.json;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nuclea.catalog.model.component.ApplicationInfo;
import com.nuclea.catalog.model.component.CatalogComponent;
import com.nuclea.catalog.model.component.ComponentType;
import com.nuclea.catalog.model.component.StackItem;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ComponentMergePatchTest {
    private CatalogComponent apply(CatalogComponent current, String body) {
        return new ComponentMergePatch(json(body), context()).applyTo(current);
    }

    @Test
    void altera_so_a_descricao() {
        CatalogComponent result = apply(aDatabase(), "{\"description\":\"Nova\"}");

        assertEquals("Nova", result.description());
        assertEquals(aDatabase().info(), result.info());
    }

    @Test
    void remove_a_descricao_com_null() {
        assertNull(apply(aDatabase(), "{\"description\":null}").description());
    }

    @Test
    void altera_so_a_versao_da_linguagem_e_preserva_o_nome_e_a_stack() {
        CatalogComponent result = apply(anApplication(), "{\"info\":{\"language\":{\"version\":\"11\"}}}");

        var info = (ApplicationInfo) result.info();
        assertEquals("java", info.language().name());
        assertEquals("11", info.language().version());
        assertEquals(anApplication().info().stack(), info.stack());
    }

    @Test
    void substitui_a_stack_pela_lista_completa_enviada() {
        String body = "{\"info\":{\"stack\":[{\"name\":\"jboss\",\"version\":\"8\"},"
            + "{\"name\":\"atlante\",\"available_versions\":[\"1\",\"2\",\"3\",\"4\"]}]}}";

        var info = (ApplicationInfo) apply(anApplication(), body).info();

        assertEquals(new StackItem.AvailableVersions("atlante", List.of("1", "2", "3", "4")), info.stack().get(1));
        assertEquals(2, info.stack().size());
    }

    @Test
    void retira_toda_a_stack_com_lista_vazia() {
        var info = (ApplicationInfo) apply(anApplication(), "{\"info\":{\"stack\":[]}}").info();

        assertEquals(List.of(), info.stack());
    }

    @Test
    void altera_a_versao_do_banco() {
        CatalogComponent result = apply(aDatabase(), "{\"info\":{\"version\":\"17\"}}");

        assertEquals("17", ((com.nuclea.catalog.model.component.ResourceInfo) result.info()).version());
    }

    @Test
    void troca_o_tipo_quando_o_corpo_remove_os_campos_do_tipo_anterior() {
        String body = "{\"type\":\"database\",\"info\":{\"language\":null,\"stack\":null,"
            + "\"technology\":\"postgres\",\"kind\":\"relational\",\"version\":\"16\"}}";

        CatalogComponent result = apply(anApplication(), body);

        assertEquals(ComponentType.DATABASE, result.type());
    }

    @Test
    void recusa_trocar_o_tipo_deixando_campos_do_tipo_anterior() {
        var erro = assertThrows(IllegalArgumentException.class, () -> apply(anApplication(),
            "{\"type\":\"database\",\"info\":{\"technology\":\"postgres\",\"kind\":\"relational\",\"version\":\"16\"}}"));

        assertTrue(erro.getMessage().contains("misturam"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"{\"name\":\"outro\"}", "{\"name\":null}"})
    void recusa_a_troca_do_nome(String body) {
        assertThrows(IllegalArgumentException.class, () -> apply(aDatabase(), body));
    }

    @ParameterizedTest
    @ValueSource(strings = {"{\"type\":null}", "{\"info\":null}", "{\"info\":{\"technology\":null}}",
        "{\"info\":{\"kind\":null}}", "{\"info\":{\"version\":\"\"}}"})
    void recusa_remover_campo_obrigatorio(String body) {
        assertThrows(IllegalArgumentException.class, () -> apply(aDatabase(), body));
    }

    @Test
    void recusa_item_de_stack_com_as_duas_formas() {
        String body = "{\"info\":{\"stack\":[{\"name\":\"atlante\",\"version\":\"1\",\"available_versions\":[\"1\"]}]}}";

        assertThrows(IllegalArgumentException.class, () -> apply(anApplication(), body));
    }

    @Test
    void recusa_valor_com_tipo_incorreto() {
        var erro = assertThrows(IllegalArgumentException.class, () -> apply(aDatabase(), "{\"info\":\"texto\"}"));

        assertTrue(erro.getMessage().contains("tipo incorreto"));
    }

    @Test
    void corpo_vazio_devolve_o_componente_atual() {
        assertEquals(aDatabase(), apply(aDatabase(), "{}"));
    }
}
