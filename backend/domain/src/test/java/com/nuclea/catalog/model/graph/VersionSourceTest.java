package com.nuclea.catalog.model.graph;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class VersionSourceTest {
    @Test
    void expoe_o_valor_do_contrato_de_cada_origem() {
        assertEquals("component", VersionSource.FIXED_IN_COMPONENT.value());
        assertEquals("product", VersionSource.CHOSEN_IN_PRODUCT.value());
    }
}
