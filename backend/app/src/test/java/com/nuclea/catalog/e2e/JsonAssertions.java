package com.nuclea.catalog.e2e;

import static org.junit.jupiter.api.Assertions.assertEquals;

import tools.jackson.core.JsonPointer;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ObjectNode;

public final class JsonAssertions {
    private JsonAssertions() {
    }

    public static void assertSameExcept(JsonNode before, JsonNode after, String... pointers) {
        assertEquals(without(before, pointers), without(after, pointers));
    }

    private static JsonNode without(JsonNode node, String... pointers) {
        JsonNode copy = node.deepCopy();
        for (String pointer : pointers) {
            remove(copy, JsonPointer.compile(pointer));
        }
        return copy;
    }

    private static void remove(JsonNode root, JsonPointer pointer) {
        JsonNode parent = root.at(pointer.head());
        if (parent instanceof ObjectNode object) {
            object.remove(pointer.last().getMatchingProperty());
        }
    }
}
