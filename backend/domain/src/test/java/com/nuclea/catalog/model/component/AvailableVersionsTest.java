package com.nuclea.catalog.model.component;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.nuclea.catalog.exception.VersionNotAvailableException;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class AvailableVersionsTest {
    private final StackItem.AvailableVersions atlante = new StackItem.AvailableVersions("atlante", List.of("1", "2", "3"));

    @Test
    void aceita_versao_entre_as_disponiveis() {
        assertDoesNotThrow(() -> atlante.requireAvailable("connector-cd-plugin", "2"));
    }

    @Test
    void recusa_versao_fora_das_disponiveis_informando_as_disponiveis() {
        var erro = assertThrows(VersionNotAvailableException.class, () -> atlante.requireAvailable("connector-cd-plugin", "4"));

        assertEquals(
            "A versão 4 do atlante não está entre as disponíveis: 1, 2, 3. Escolha uma delas para o componente connector-cd-plugin.",
            erro.getMessage());
        assertEquals(List.of("1", "2", "3"), erro.availableVersions());
        assertEquals("connector-cd-plugin", erro.component());
        assertEquals("atlante", erro.technology());
        assertEquals("4", erro.version());
    }

    @Test
    void compara_versoes_como_texto() {
        assertThrows(VersionNotAvailableException.class, () -> new StackItem.AvailableVersions("jdk", List.of("8")).requireAvailable("c", "8.0"));
    }

    @Test
    void recusa_lista_vazia_ausente_repetida_ou_com_item_em_branco() {
        assertThrows(IllegalArgumentException.class, () -> new StackItem.AvailableVersions("atlante", List.of()));
        assertThrows(IllegalArgumentException.class, () -> new StackItem.AvailableVersions("atlante", null));
        assertThrows(IllegalArgumentException.class, () -> new StackItem.AvailableVersions("atlante", List.of("1", "1")));
        assertThrows(IllegalArgumentException.class, () -> new StackItem.AvailableVersions("atlante", Arrays.asList("1", " ")));
        assertThrows(IllegalArgumentException.class, () -> new StackItem.AvailableVersions(" ", List.of("1")));
    }

    @Test
    void renomeia_preservando_a_forma() {
        assertEquals(new StackItem.AvailableVersions("x", List.of("1")), new StackItem.AvailableVersions("a", List.of("1")).withName("x"));
        assertEquals(new StackItem.FixedVersion("x", "8"), new StackItem.FixedVersion("jboss", "8").withName("x"));
    }

    @Test
    void item_fixo_exige_nome_e_versao() {
        assertThrows(IllegalArgumentException.class, () -> new StackItem.FixedVersion("", "8"));
        assertThrows(IllegalArgumentException.class, () -> new StackItem.FixedVersion("jboss", null));
    }
}
