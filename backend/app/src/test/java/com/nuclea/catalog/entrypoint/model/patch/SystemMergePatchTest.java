package com.nuclea.catalog.entrypoint.model.patch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.nuclea.catalog.model.system.ChosenVersion;
import com.nuclea.catalog.model.system.ProductSystem;
import com.nuclea.catalog.model.system.SystemComponent;
import java.util.List;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class SystemMergePatchTest {
    private static final JsonMapper MAPPER = JsonMapper.builder().build();
    private static final ProductSystem CURRENT = new ProductSystem("pcr", List.of(
        new SystemComponent("connector-cd-plugin", "3", List.of(new ChosenVersion("atlante", "2"))),
        new SystemComponent("db-firp-core", null, List.of())));

    private ProductSystem apply(String body) {
        return new SystemMergePatch(MAPPER, MAPPER.readTree(body)).applyTo(CURRENT);
    }

    @Test
    void substitui_a_lista_de_componentes_inteira() {
        var updated = apply("{\"components\":[{\"component\":\"connector-cd-plugin\",\"version\":\"4\"}]}");

        assertEquals(
            new ProductSystem("pcr", List.of(new SystemComponent("connector-cd-plugin", "4", List.of()))), updated);
    }

    @Test
    void corpo_vazio_mantem_o_sistema_gravado() {
        assertEquals(CURRENT, apply("{}"));
    }

    @Test
    void lista_vazia_retira_todos_os_componentes() {
        assertEquals(new ProductSystem("pcr", List.of()), apply("{\"components\":[]}"));
    }

    @Test
    void aceita_o_produto_igual_ao_atual() {
        assertEquals(CURRENT, apply("{\"product\":\"pcr\"}"));
    }

    @Test
    void recusa_produto_divergente() {
        assertThrows(IllegalArgumentException.class, () -> apply("{\"product\":\"sgr\"}"));
    }

    @Test
    void recusa_produto_nulo() {
        assertThrows(IllegalArgumentException.class, () -> apply("{\"product\":null}"));
    }

    @Test
    void recusa_componente_sem_o_nome() {
        assertThrows(IllegalArgumentException.class, () -> apply("{\"components\":[{\"version\":\"1\"}]}"));
    }

    @Test
    void recusa_corpo_que_nao_e_objeto() {
        assertThrows(IllegalArgumentException.class, () -> apply("[]"));
    }

    @Test
    void recusa_valores_com_tipo_incorreto() {
        assertThrows(IllegalArgumentException.class, () -> apply("{\"components\":\"a\"}"));
    }
}
