package com.nuclea.catalog.gateway.mongo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nuclea.catalog.model.system.ChosenVersion;
import com.nuclea.catalog.model.system.ProductSystem;
import com.nuclea.catalog.model.system.SystemComponent;
import java.util.List;
import java.util.Set;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.springframework.data.mongodb.core.query.Update;

class SystemDocumentTest {
    private static final SystemComponent APPLICATION =
        new SystemComponent("connector-cd-plugin", "3", List.of(new ChosenVersion("atlante", "2")));
    private static final SystemComponent DATABASE = new SystemComponent("db-firp-core", null, List.of());

    @Test
    void converte_o_sistema_de_ida_e_volta() {
        var system = new ProductSystem("pcr", List.of(APPLICATION, DATABASE));

        assertEquals(system, SystemDocument.fromDomain(system).toDomain());
    }

    @Test
    void item_sem_versao_e_sem_stack_fica_sem_os_campos_no_documento() {
        var document = SystemDocument.fromDomain(new ProductSystem("pcr", List.of(DATABASE)));

        SystemItemDocument item = document.components().getFirst();

        assertNull(item.version());
        assertNull(item.stack());
    }

    @Test
    void sistema_sem_componentes_fica_sem_o_campo_components() {
        var document = SystemDocument.fromDomain(new ProductSystem("pcr", List.of()));

        assertNull(document.components());
        assertEquals(new ProductSystem("pcr", List.of()), document.toDomain());
    }

    @Test
    void lista_igual_a_gravada_nao_gera_alteracao() {
        var system = new ProductSystem("pcr", List.of(APPLICATION, DATABASE));

        assertTrue(SystemDocument.changes(system, system).getUpdateObject().isEmpty());
    }

    @Test
    void lista_alterada_grava_so_o_caminho_components_e_nunca_o_produto() {
        var previous = new ProductSystem("pcr", List.of(APPLICATION, DATABASE));
        var updated = new ProductSystem("pcr", List.of(APPLICATION));

        Document update = SystemDocument.changes(previous, updated).getUpdateObject();

        assertEquals(Set.of("$set"), update.keySet());
        assertEquals(Set.of("components"), update.get("$set", Document.class).keySet());
    }

    @Test
    void lista_esvaziada_remove_o_campo_components() {
        var previous = new ProductSystem("pcr", List.of(DATABASE));

        Update update = SystemDocument.changes(previous, new ProductSystem("pcr", List.of()));

        assertEquals(Set.of("$unset"), update.getUpdateObject().keySet());
        assertEquals(Set.of("components"), update.getUpdateObject().get("$unset", Document.class).keySet());
    }
}
