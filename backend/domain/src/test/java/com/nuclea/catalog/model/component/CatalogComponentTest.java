package com.nuclea.catalog.model.component;

import static com.nuclea.catalog.support.Fixtures.aDatabase;
import static com.nuclea.catalog.support.Fixtures.anApplication;
import static com.nuclea.catalog.support.Fixtures.anApplicationWith;
import static com.nuclea.catalog.support.Fixtures.atlante;
import static com.nuclea.catalog.support.Fixtures.jboss;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nuclea.catalog.model.dictionary.ControlledValue;
import com.nuclea.catalog.model.dictionary.DictionaryTerm;
import com.nuclea.catalog.model.dictionary.Resolution;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class CatalogComponentTest {
    @Test
    void aplicacao_preserva_item_fixo_e_item_com_versoes_disponiveis() {
        var stack = anApplication().info().stack();

        assertEquals(List.of(jboss(), atlante("1", "2", "3")), stack);
        assertEquals(List.of(atlante("1", "2", "3")), anApplication().availableVersionItems());
        assertEquals(Optional.empty(), anApplication().availableItem("jboss"));
    }

    @Test
    void recusa_info_incompativel_com_o_tipo() {
        var info = new ResourceInfo("kafka", ComponentKind.QUEUE, "3");

        var erro = assertThrows(IllegalArgumentException.class,
            () -> new CatalogComponent("fila", ComponentType.DATABASE, null, info));

        assertTrue(erro.getMessage().contains("messaging"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"Firp", "-a", "a b"})
    void recusa_nome_fora_do_formato(String name) {
        var info = new ExternalInfo(ComponentKind.PERSON);

        assertThrows(IllegalArgumentException.class, () -> new CatalogComponent(name, ComponentType.EXTERNAL, null, info));
    }

    @Test
    void aceita_nome_com_pontos_e_recusa_tipo_ou_info_ausentes() {
        var info = new ExternalInfo(ComponentKind.PERSON);

        assertEquals("atl.client.batch.01", new CatalogComponent("atl.client.batch.01", ComponentType.EXTERNAL, " ", info).name());
        assertNull(new CatalogComponent("a", ComponentType.EXTERNAL, " ", info).description());
        assertThrows(NullPointerException.class, () -> new CatalogComponent("a", null, null, info));
        assertThrows(NullPointerException.class, () -> new CatalogComponent("a", ComponentType.EXTERNAL, null, null));
    }

    @Test
    void substitui_os_valores_controlados_pelas_chaves_resolvidas() {
        var component = anApplicationWith(new StackItem.FixedVersion("JBoss", "8"));
        Map<ControlledValue, DictionaryTerm> terms = new HashMap<>();
        for (ControlledValue value : component.controlledValues()) {
            terms.put(value, DictionaryTerm.newTerm(value.categories().iterator().next(), value.value().toLowerCase(), value.value()));
        }

        var resolved = component.withResolvedValues(new Resolution(terms, List.of()));

        assertEquals("jboss", resolved.info().stack().get(0).name());
        assertEquals("java", ((ApplicationInfo) resolved.info()).language().name());
        assertEquals(2, component.controlledValues().size());
    }

    @Test
    void resolve_a_tecnologia_de_banco() {
        var database = aDatabase();
        var value = database.controlledValues().get(0);
        var term = DictionaryTerm.newTerm(value.categories().iterator().next(), "postgres", "PostgreSQL");

        var resolved = database.withResolvedValues(new Resolution(Map.of(value, term), List.of()));

        assertEquals("postgres", ((ResourceInfo) resolved.info()).technology());
        assertEquals("16", ((ResourceInfo) resolved.info()).version());
    }

    @Test
    void identifica_tecnologias_incluidas_retiradas_e_alteradas() {
        var previous = anApplicationWith(jboss(), atlante("1", "2"));
        var current = anApplicationWith(atlante("1", "2", "3"), new StackItem.FixedVersion("jdk", "21"));

        var changes = current.stackChanges(previous);

        assertEquals(List.of(new StackItem.FixedVersion("jdk", "21")), changes.added());
        assertEquals(List.of(jboss()), changes.removed());
        assertEquals(List.of(new StackChange(atlante("1", "2"), atlante("1", "2", "3"))), changes.changed());
    }

    @Test
    void stack_igual_nao_tem_alteracoes() {
        var changes = anApplication().stackChanges(anApplication());

        assertEquals(List.of(), changes.added());
        assertEquals(List.of(), changes.removed());
        assertEquals(List.of(), changes.changed());
    }
}
