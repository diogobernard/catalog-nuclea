package com.nuclea.catalog.entrypoint.model.components;

import static com.nuclea.catalog.support.EntrypointFixtures.aDatabase;
import static com.nuclea.catalog.support.EntrypointFixtures.aPerson;
import static com.nuclea.catalog.support.EntrypointFixtures.aQueue;
import static com.nuclea.catalog.support.EntrypointFixtures.anApplication;
import static com.nuclea.catalog.support.PatchTestSupport.json;
import static com.nuclea.catalog.support.PatchTestSupport.mapper;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.nuclea.catalog.model.component.CatalogComponent;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;

class ComponentResponseTest {
    private static JsonNode serialized(CatalogComponent component) {
        return mapper().valueToTree(ComponentResponse.fromDomain(component));
    }

    @Test
    void aplicacao_traz_as_duas_formas_de_item_de_stack() {
        assertEquals(json("""
            {"name":"connector-cd-plugin","type":"application","description":"Conector de crédito e débito",
             "info":{"language":{"name":"java","version":"8"},
                     "stack":[{"name":"jboss","version":"8"},
                              {"name":"atlante","available_versions":["1","2","3"]}]}}"""),
            serialized(anApplication()));
    }

    @Test
    void banco_traz_tecnologia_subtipo_e_versao() {
        assertEquals(json("""
            {"name":"db-firp-core","type":"database","description":"Base transacional do FIRP",
             "info":{"technology":"postgres","kind":"relational","version":"16"}}"""),
            serialized(aDatabase()));
    }

    @Test
    void mensageria_omite_a_descricao_ausente() {
        assertEquals(json("""
            {"name":"topic-firp-events","type":"messaging",
             "info":{"technology":"kafka","kind":"topic","version":"3"}}"""),
            serialized(aQueue()));
    }

    @Test
    void elemento_externo_traz_so_o_subtipo() {
        assertEquals(json("""
            {"name":"cliente","type":"external","description":"Portador do cartão","info":{"kind":"person"}}"""),
            serialized(aPerson()));
    }
}
