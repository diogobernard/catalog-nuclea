package com.nuclea.catalog.entrypoint.model.components;

import static com.nuclea.catalog.support.EntrypointFixtures.aDatabase;
import static com.nuclea.catalog.support.EntrypointFixtures.aPerson;
import static com.nuclea.catalog.support.EntrypointFixtures.aQueue;
import static com.nuclea.catalog.support.EntrypointFixtures.anApplication;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nuclea.catalog.model.component.CatalogComponent;
import java.util.List;
import org.junit.jupiter.api.Test;

class ComponentRequestTest {
    private static final List<StackItemRequest> STACK = List.of(
        new StackItemRequest("jboss", "8", null),
        new StackItemRequest("atlante", null, List.of("1", "2", "3")));

    private static ComponentRequest request(String type, InfoRequest info) {
        return new ComponentRequest("c1", type, null, info);
    }

    @Test
    void converte_aplicacao_com_as_duas_formas_de_stack() {
        var info = new InfoRequest(new LanguageRequest("java", "8"), STACK, null, null, null);
        var request = new ComponentRequest("connector-cd-plugin", "application", "Conector de crédito e débito", info);

        assertEquals(anApplication(), request.toDomain());
    }

    @Test
    void converte_aplicacao_sem_stack() {
        var info = new InfoRequest(new LanguageRequest("java", "8"), null, null, null, null);

        CatalogComponent component = request("application", info).toDomain();

        assertEquals(List.of(), component.info().stack());
    }

    @Test
    void converte_banco_de_dados() {
        var info = new InfoRequest(null, null, "postgres", "relational", "16");
        var request = new ComponentRequest("db-firp-core", "database", "Base transacional do FIRP", info);

        assertEquals(aDatabase(), request.toDomain());
    }

    @Test
    void converte_mensageria() {
        var info = new InfoRequest(null, List.of(), "kafka", "topic", "3");
        var request = new ComponentRequest("topic-firp-events", "messaging", null, info);

        assertEquals(aQueue(), request.toDomain());
    }

    @Test
    void converte_elemento_externo() {
        var request = new ComponentRequest("cliente", "external", "Portador do cartão", new InfoRequest(null, null, null, "person", null));

        assertEquals(aPerson(), request.toDomain());
    }

    @Test
    void recusa_tipo_desconhecido() {
        var info = new InfoRequest(null, null, "postgres", "relational", "16");

        assertThrows(IllegalArgumentException.class, () -> request("cache", info).toDomain());
    }

    @Test
    void recusa_aplicacao_sem_linguagem() {
        var info = new InfoRequest(null, STACK, null, null, null);

        var erro = assertThrows(IllegalArgumentException.class, () -> request("application", info).toDomain());

        assertTrue(erro.getMessage().contains("linguagem"));
    }

    @Test
    void recusa_aplicacao_com_campos_de_banco() {
        var info = new InfoRequest(new LanguageRequest("java", "8"), null, "postgres", null, null);

        var erro = assertThrows(IllegalArgumentException.class, () -> request("application", info).toDomain());

        assertTrue(erro.getMessage().contains("misturam"));
    }

    @Test
    void recusa_banco_com_campos_de_aplicacao() {
        var info = new InfoRequest(new LanguageRequest("java", "8"), null, "postgres", "relational", "16");

        assertThrows(IllegalArgumentException.class, () -> request("database", info).toDomain());
    }

    @Test
    void recusa_banco_com_stack() {
        var info = new InfoRequest(null, STACK, "postgres", "relational", "16");

        assertThrows(IllegalArgumentException.class, () -> request("database", info).toDomain());
    }

    @Test
    void recusa_externo_com_versao() {
        var info = new InfoRequest(null, null, null, "person", "1");

        assertThrows(IllegalArgumentException.class, () -> request("external", info).toDomain());
    }

    @Test
    void recusa_subtipo_incompativel_com_o_tipo() {
        var info = new InfoRequest(null, null, "postgres", "queue", "16");

        assertThrows(IllegalArgumentException.class, () -> request("database", info).toDomain());
    }

    @Test
    void recusa_banco_sem_subtipo() {
        var info = new InfoRequest(null, null, "postgres", null, "16");

        assertThrows(IllegalArgumentException.class, () -> request("database", info).toDomain());
    }

    @Test
    void trata_campo_de_outro_tipo_em_branco_como_ausente() {
        var info = new InfoRequest(new LanguageRequest("java", "8"), null, "  ", null, "");

        CatalogComponent component = request("application", info).toDomain();

        assertEquals(List.of(), component.info().stack());
    }
}
