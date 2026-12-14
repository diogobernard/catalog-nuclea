package com.nuclea.catalog.entrypoint.model.patch;

import java.util.Map;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.JsonNodeFactory;
import tools.jackson.databind.node.ObjectNode;

/**
 * JSON Merge Patch (RFC 7396) sobre a árvore JSON. Além da RFC, lista ou texto vazio remove o campo, porque
 * vazio equivale a ausente no catálogo.
 */
public final class JsonMergePatch {
    public static final String MEDIA_TYPE = "application/merge-patch+json";

    private JsonMergePatch() {
    }

    public static JsonNode apply(JsonNode target, JsonNode patch) {
        if (!patch.isObject()) {
            return patch;
        }
        ObjectNode merged = target != null && target.isObject() ? ((ObjectNode) target).deepCopy() : JsonNodeFactory.instance.objectNode();
        for (Map.Entry<String, JsonNode> field : patch.properties()) {
            mergeField(merged, field.getKey(), field.getValue());
        }
        return merged;
    }

    private static void mergeField(ObjectNode merged, String name, JsonNode value) {
        if (removesField(value)) {
            merged.remove(name);
            return;
        }
        merged.set(name, apply(merged.get(name), value));
    }

    private static boolean removesField(JsonNode value) {
        return value.isNull() || (value.isArray() && value.isEmpty()) || (value.isString() && value.asString().isEmpty());
    }
}
