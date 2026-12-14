package com.nuclea.catalog.gateway.mongo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nuclea.catalog.model.component.ApplicationInfo;
import com.nuclea.catalog.model.component.CatalogComponent;
import com.nuclea.catalog.model.component.ComponentInfo;
import com.nuclea.catalog.model.component.ComponentKind;
import com.nuclea.catalog.model.component.ComponentType;
import com.nuclea.catalog.model.component.ExternalInfo;
import com.nuclea.catalog.model.component.Language;
import com.nuclea.catalog.model.component.ResourceInfo;
import com.nuclea.catalog.model.component.StackItem;
import java.util.List;
import org.bson.Document;
import org.junit.jupiter.api.Test;

class ComponentDocumentChangesTest {
    private static final StackItem JBOSS = new StackItem.FixedVersion("jboss", "8");
    private static final StackItem ATLANTE = new StackItem.AvailableVersions("atlante", List.of("1", "2"));

    private final CatalogComponent current = application("Conector", "8", JBOSS, ATLANTE);

    @Test
    void so_a_description_alterada_entra_no_set() {
        var update = changes(current, application("Nova", "8", JBOSS, ATLANTE));

        assertEquals(new Document("$set", new Document("description", "Nova")), update);
    }

    @Test
    void so_a_versao_da_linguagem_alterada_entra_no_set() {
        var update = changes(current, application("Conector", "21", JBOSS, ATLANTE));

        assertEquals(new Document("$set", new Document("info.language.version", "21")), update);
    }

    @Test
    void lista_alterada_vai_inteira_no_caminho_dela() {
        var more = new StackItem.AvailableVersions("atlante", List.of("1", "2", "3"));

        var update = changes(current, application("Conector", "8", JBOSS, more));

        var stack = List.of(new StackItemDocument("jboss", "8", null), new StackItemDocument("atlante", null, List.of("1", "2", "3")));
        assertEquals(new Document("$set", new Document("info.stack", stack)), update);
    }

    @Test
    void description_removida_e_stack_esvaziada_entram_no_unset() {
        var update = changes(current, application(null, "8"));

        assertEquals(new Document("$unset", new Document("description", true).append("info.stack", true)), unsetAsBoolean(update));
    }

    @Test
    void sem_mudanca_o_update_fica_vazio() {
        assertTrue(changes(current, application("Conector", "8", JBOSS, ATLANTE)).isEmpty());
    }

    @Test
    void subtipo_alterado_no_banco_entra_no_set() {
        var relational = resource(ComponentKind.RELATIONAL, "16");
        var nonRelational = resource(ComponentKind.NON_RELATIONAL, "17");

        var update = changes(relational, nonRelational);

        assertEquals(new Document("$set", new Document("info.kind", "non-relational").append("info.version", "17")), update);
    }

    @Test
    void troca_de_tipo_regrava_type_e_info() {
        var external = new CatalogComponent(
            "db-firp-core", ComponentType.EXTERNAL, null, new ExternalInfo(ComponentKind.SYSTEM));

        var update = changes(resource(ComponentKind.RELATIONAL, "16"), external);

        var info = new ComponentInfoDocument(null, null, null, "system", null);
        assertEquals(new Document("$set", new Document("type", "external").append("info", info)), update);
    }

    private static Document changes(CatalogComponent previous, CatalogComponent updated) {
        return ComponentDocument.changes(previous, updated).getUpdateObject();
    }

    private static Document unsetAsBoolean(Document update) {
        var unset = update.get("$unset", Document.class);
        var normalized = new Document();
        unset.keySet().forEach(path -> normalized.append(path, true));
        return new Document("$unset", normalized);
    }

    private static CatalogComponent resource(ComponentKind kind, String version) {
        ComponentInfo info = new ResourceInfo("postgres", kind, version);
        return new CatalogComponent("db-firp-core", ComponentType.DATABASE, null, info);
    }

    private static CatalogComponent application(String description, String languageVersion, StackItem... stack) {
        var info = new ApplicationInfo(new Language("java", languageVersion), List.of(stack));
        return new CatalogComponent("connector-cd-plugin", ComponentType.APPLICATION, description, info);
    }
}
