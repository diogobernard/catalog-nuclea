package com.nuclea.catalog.entrypoint.model.components;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.nuclea.catalog.model.component.StackItem;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;

class StackItemRequestTest {
    @Test
    void converte_versao_fixa() {
        assertEquals(new StackItem.FixedVersion("jboss", "8"), new StackItemRequest("jboss", "8", null).toDomain());
    }

    @Test
    void converte_versoes_disponiveis() {
        var item = new StackItemRequest("atlante", null, List.of("1", "2"));

        assertEquals(new StackItem.AvailableVersions("atlante", List.of("1", "2")), item.toDomain());
    }

    @Test
    void trata_versoes_disponiveis_vazias_como_ausentes_e_usa_a_versao_fixa() {
        assertEquals(new StackItem.FixedVersion("jboss", "8"), new StackItemRequest("jboss", "8", List.of()).toDomain());
    }

    @Test
    void recusa_item_com_as_duas_formas() {
        var item = new StackItemRequest("atlante", "1", List.of("1", "2"));

        assertThrows(IllegalArgumentException.class, item::toDomain);
    }

    @ParameterizedTest
    @NullAndEmptySource
    void recusa_item_sem_nenhuma_das_formas(String version) {
        var item = new StackItemRequest("atlante", version, List.of());

        assertThrows(IllegalArgumentException.class, item::toDomain);
    }

    @Test
    void recusa_versoes_disponiveis_repetidas() {
        var item = new StackItemRequest("atlante", null, List.of("1", "1"));

        assertThrows(IllegalArgumentException.class, item::toDomain);
    }
}
