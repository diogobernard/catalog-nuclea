package com.nuclea.catalog.model.integration;

import static com.nuclea.catalog.support.Fixtures.aDatabase;
import static com.nuclea.catalog.support.Fixtures.aPerson;
import static com.nuclea.catalog.support.Fixtures.anApplication;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.nuclea.catalog.exception.InvalidPermissionException;
import com.nuclea.catalog.exception.MissingProtocolException;
import com.nuclea.catalog.model.dictionary.DictionaryCategory;
import com.nuclea.catalog.model.dictionary.DictionaryTerm;
import com.nuclea.catalog.model.dictionary.Resolution;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class IntegrationTest {
    private static Integration integration(Permission permission) {
        return new Integration(null, "pcr", "a", "b", IntegrationMode.SYNC, "jdbc", permission, "Grava");
    }

    @Test
    void exige_permissao_quando_envolve_banco() {
        var origem = anApplication();

        assertThrows(InvalidPermissionException.class, () -> integration(null).requirePermissionFor(origem, aDatabase()));
        assertThrows(InvalidPermissionException.class, () -> integration(null).requirePermissionFor(aDatabase(), origem));
        assertDoesNotThrow(() -> integration(Permission.WRITE).requirePermissionFor(origem, aDatabase()));
    }

    @Test
    void recusa_permissao_sem_banco() {
        var erro = assertThrows(InvalidPermissionException.class,
            () -> integration(Permission.READ).requirePermissionFor(anApplication(), aPerson()));

        assertEquals("A permissão só se aplica a integrações com banco de dados. Remova o campo permission.", erro.getMessage());
        assertDoesNotThrow(() -> integration(null).requirePermissionFor(anApplication(), aPerson()));
    }

    @Test
    void recusa_origem_igual_ao_destino() {
        assertThrows(IllegalArgumentException.class,
            () -> new Integration(null, "pcr", "a", "a", IntegrationMode.ASYNC, "amqp", null, null));
    }

    @Test
    void recusa_campos_obrigatorios_ausentes() {
        assertThrows(IllegalArgumentException.class, () -> new Integration(null, "", "a", "b", IntegrationMode.SYNC, "x", null, null));
        assertThrows(IllegalArgumentException.class, () -> new Integration(null, "p", "", "b", IntegrationMode.SYNC, "x", null, null));
        assertThrows(IllegalArgumentException.class, () -> new Integration(null, "p", "a", "", IntegrationMode.SYNC, "x", null, null));
        assertThrows(NullPointerException.class, () -> new Integration(null, "p", "a", "b", null, "x", null, null));
    }

    @Test
    void exige_protocolo_apenas_entre_aplicacoes_e_externos() {
        var absent = new Integration(null, "p", "a", "b", IntegrationMode.SYNC, " ", null, null);
        assertThrows(MissingProtocolException.class, () -> absent.requireProtocolFor(anApplication(), aPerson()));
        assertDoesNotThrow(() -> absent.requireProtocolFor(aDatabase(), anApplication()));
        assertDoesNotThrow(() -> absent.requireProtocolFor(anApplication(), aDatabase()));
        assertDoesNotThrow(() -> integration(null).requireProtocolFor(anApplication(), aPerson()));
        assertEquals(List.of(), absent.controlledValues());
        assertNull(absent.withResolvedValues(new Resolution(Map.of(), List.of())).protocol());
    }

    @Test
    void expoe_chave_identificador_e_descricao_sem_texto_vazio() {
        var created = new Integration(null, "pcr", "a", "b", IntegrationMode.SYNC, "https", null, " ").withId("1");

        assertEquals(new IntegrationKey("pcr", "a", "b"), created.key());
        assertEquals("1", created.id());
        assertNull(created.description());
    }

    @Test
    void substitui_o_protocolo_pela_chave_resolvida() {
        var value = integration(null).controlledValues().get(0);
        var term = DictionaryTerm.newTerm(DictionaryCategory.PROTOCOL, "jdbc", "JDBC");

        var resolved = integration(null).withResolvedValues(new Resolution(Map.of(value, term), List.of()));

        assertEquals("jdbc", resolved.protocol());
    }

    @Test
    void converte_modo_e_permissao_pelo_valor() {
        assertEquals(IntegrationMode.ASYNC, IntegrationMode.fromValue("async"));
        assertEquals("write", Permission.WRITE.value());
        assertEquals(Permission.READ, Permission.fromValue("read"));
        assertEquals("sync", IntegrationMode.SYNC.value());
        assertThrows(IllegalArgumentException.class, () -> IntegrationMode.fromValue("x"));
        assertThrows(IllegalArgumentException.class, () -> Permission.fromValue("x"));
    }
}
