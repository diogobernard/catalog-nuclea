package com.nuclea.catalog.gateway.mongo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.data.mongodb.core.query.Criteria.where;

import com.nuclea.catalog.exception.ComponentNameInUseException;
import com.nuclea.catalog.model.component.ApplicationInfo;
import com.nuclea.catalog.model.component.CatalogComponent;
import com.nuclea.catalog.model.component.ComponentKind;
import com.nuclea.catalog.model.component.ComponentType;
import com.nuclea.catalog.model.component.ExternalInfo;
import com.nuclea.catalog.model.component.Language;
import com.nuclea.catalog.model.component.ResourceInfo;
import com.nuclea.catalog.model.component.StackItem;
import com.nuclea.catalog.support.MongoIntegrationTest;
import java.util.List;
import java.util.Optional;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

class MongoComponentGatewayIT extends MongoIntegrationTest {
    private static final StackItem JBOSS = new StackItem.FixedVersion("jboss", "8");
    private static final StackItem ATLANTE = new StackItem.AvailableVersions("atlante", List.of("1", "2", "3"));

    private final CatalogComponent application = application("Conector", "8", JBOSS, ATLANTE);
    private final CatalogComponent database = new CatalogComponent(
        "db-firp-core", ComponentType.DATABASE, null, new ResourceInfo("postgres", ComponentKind.RELATIONAL, "16"));
    private final CatalogComponent external =
        new CatalogComponent("cliente", ComponentType.EXTERNAL, null, new ExternalInfo(ComponentKind.PERSON));

    @Autowired
    private MongoComponentGateway gateway;

    @Test
    void grava_e_le_as_duas_formas_de_stack_e_os_tres_formatos_de_info() {
        List.of(application, database, external).forEach(gateway::insert);

        assertEquals(Optional.of(application), gateway.findByName("connector-cd-plugin"));
        assertEquals(Optional.of(database), gateway.findByName("db-firp-core"));
        assertEquals(Optional.of(external), gateway.findByName("cliente"));
        assertEquals(Optional.empty(), gateway.findByName("xyz"));
    }

    @Test
    void grava_o_documento_em_snake_case_sem_campos_nulos() {
        gateway.insert(application);
        gateway.insert(database);

        var stored = stored("connector-cd-plugin");
        var stack = stored.get("info", Document.class).getList("stack", Document.class);
        assertEquals(new Document("name", "jboss").append("version", "8"), stack.get(0));
        assertEquals(new Document("name", "atlante").append("available_versions", List.of("1", "2", "3")), stack.get(1));
        assertFalse(stored("db-firp-core").containsKey("description"));
        assertFalse(stored("db-firp-core").get("info", Document.class).containsKey("language"));
    }

    @Test
    void update_so_da_versao_da_linguagem_preserva_o_restante_do_documento() {
        gateway.insert(application);
        mongo.updateFirst(byName("connector-cd-plugin"), Update.update("description", "Alterada no banco"), "components");

        gateway.update(application, application("Conector", "21", JBOSS, ATLANTE));

        var stored = stored("connector-cd-plugin");
        assertEquals("Alterada no banco", stored.getString("description"));
        assertEquals(new Document("name", "java").append("version", "21"), stored.get("info", Document.class).get("language"));
    }

    @Test
    void remove_a_description_com_unset_e_nao_grava_stack_vazia() {
        gateway.insert(application);

        gateway.update(application, application(null, "8"));

        var stored = stored("connector-cd-plugin");
        assertFalse(stored.containsKey("description"));
        assertFalse(stored.get("info", Document.class).containsKey("stack"));
        assertEquals(List.of(), gateway.findByName("connector-cd-plugin").orElseThrow().info().stack());
    }

    @Test
    void grava_a_lista_de_stack_inteira_quando_ela_muda() {
        gateway.insert(application);
        var more = new StackItem.AvailableVersions("atlante", List.of("1", "2", "3", "4"));
        var changed = application("Conector", "8", JBOSS, more);

        gateway.update(application, changed);

        assertEquals(Optional.of(changed), gateway.findByName("connector-cd-plugin"));
    }

    @Test
    void troca_de_tipo_regrava_type_e_info_sem_restos_do_formato_anterior() {
        gateway.insert(application);
        var asExternal = new CatalogComponent(
            "connector-cd-plugin", ComponentType.EXTERNAL, "Conector", new ExternalInfo(ComponentKind.SYSTEM));

        gateway.update(application, asExternal);

        assertEquals(new Document("kind", "system"), stored("connector-cd-plugin").get("info", Document.class));
        assertEquals(Optional.of(asExternal), gateway.findByName("connector-cd-plugin"));
    }

    @Test
    void update_sem_mudanca_nao_grava() {
        gateway.insert(application);

        gateway.update(application, application);

        assertEquals(Optional.of(application), gateway.findByName("connector-cd-plugin"));
    }

    @Test
    void nome_duplicado_vira_excecao_do_dominio() {
        gateway.insert(database);

        assertThrows(ComponentNameInUseException.class, () -> gateway.insert(database));
    }

    @Test
    void consulta_por_nomes_lista_por_tipo_e_exclui() {
        List.of(application, database, external).forEach(gateway::insert);

        assertEquals(
            List.of(application, database), gateway.findByNames(List.of("db-firp-core", "connector-cd-plugin")));
        assertEquals(List.of("cliente", "connector-cd-plugin", "db-firp-core"), names(gateway.list(null)));
        assertEquals(List.of(database), gateway.list(ComponentType.DATABASE));

        gateway.delete("db-firp-core");

        assertEquals(Optional.empty(), gateway.findByName("db-firp-core"));
        assertTrue(gateway.list(ComponentType.DATABASE).isEmpty());
    }

    private static List<String> names(List<CatalogComponent> components) {
        return components.stream().map(CatalogComponent::name).toList();
    }

    private Document stored(String name) {
        return mongo.findById(name, Document.class, "components");
    }

    private static Query byName(String name) {
        return Query.query(where("_id").is(name));
    }

    private static CatalogComponent application(String description, String languageVersion, StackItem... stack) {
        var info = new ApplicationInfo(new Language("java", languageVersion), List.of(stack));
        return new CatalogComponent("connector-cd-plugin", ComponentType.APPLICATION, description, info);
    }
}
