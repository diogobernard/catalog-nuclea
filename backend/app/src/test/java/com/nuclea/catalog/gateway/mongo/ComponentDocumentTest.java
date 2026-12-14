package com.nuclea.catalog.gateway.mongo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nuclea.catalog.model.component.ApplicationInfo;
import com.nuclea.catalog.model.component.CatalogComponent;
import com.nuclea.catalog.model.component.ComponentKind;
import com.nuclea.catalog.model.component.ComponentType;
import com.nuclea.catalog.model.component.ExternalInfo;
import com.nuclea.catalog.model.component.Language;
import com.nuclea.catalog.model.component.ResourceInfo;
import com.nuclea.catalog.model.component.StackItem;
import com.nuclea.catalog.support.LogCapture;
import java.util.List;
import org.junit.jupiter.api.Test;

class ComponentDocumentTest {
    private static final StackItem JBOSS = new StackItem.FixedVersion("jboss", "8");
    private static final StackItem ATLANTE = new StackItem.AvailableVersions("atlante", List.of("1", "2", "3"));

    private final CatalogComponent application = application("Conector", "8", JBOSS, ATLANTE);
    private final CatalogComponent database = new CatalogComponent(
        "db-firp-core", ComponentType.DATABASE, null, new ResourceInfo("postgres", ComponentKind.RELATIONAL, "16"));
    private final CatalogComponent external =
        new CatalogComponent("cliente", ComponentType.EXTERNAL, null, new ExternalInfo(ComponentKind.PERSON));

    @Test
    void converte_ida_e_volta_os_tres_formatos_de_info() {
        for (CatalogComponent component : List.of(application, database, external)) {
            assertEquals(component, ComponentDocument.fromDomain(component).toDomain());
        }
    }

    @Test
    void preserva_as_duas_formas_de_item_de_stack() {
        var stack = ComponentDocument.fromDomain(application).info().stack();

        assertEquals(new StackItemDocument("jboss", "8", null), stack.get(0));
        assertEquals(new StackItemDocument("atlante", null, List.of("1", "2", "3")), stack.get(1));
    }

    @Test
    void converte_stack_vazia_em_campo_ausente_e_le_o_campo_ausente_como_lista_vazia() {
        var withoutStack = application("Conector", "8");

        var document = ComponentDocument.fromDomain(withoutStack);

        assertNull(document.info().stack());
        assertEquals(List.of(), document.toDomain().info().stack());
    }

    @Test
    void ignora_item_de_stack_sem_versao_e_registra_aviso() {
        var malformed = new ComponentInfoDocument(
            new ComponentInfoDocument.LanguageDocument("java", "8"),
            List.of(new StackItemDocument("jboss", null, null), new StackItemDocument("atlante", "1", null)),
            null, null, null);
        var document = new ComponentDocument("connector", "application", null, malformed);

        try (LogCapture logs = LogCapture.of(ComponentInfoDocument.class)) {
            var stack = document.toDomain().info().stack();

            assertEquals(List.of(new StackItem.FixedVersion("atlante", "1")), stack);
            assertEquals(1, logs.messages().size());
            assertTrue(logs.messages().getFirst().contains("evento=documento_inesperado recurso=components"));
            assertTrue(logs.messages().getFirst().contains("componente=connector"));
        }
    }

    private static CatalogComponent application(String description, String languageVersion, StackItem... stack) {
        var info = new ApplicationInfo(new Language("java", languageVersion), List.of(stack));
        return new CatalogComponent("connector-cd-plugin", ComponentType.APPLICATION, description, info);
    }
}
