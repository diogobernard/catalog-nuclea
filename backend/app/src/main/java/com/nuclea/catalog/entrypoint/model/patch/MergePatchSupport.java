package com.nuclea.catalog.entrypoint.model.patch;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

final class MergePatchSupport {
    static final String MALFORMED_PATCH =
        "O corpo da alteração tem valores com tipo incorreto. Corrija o corpo e envie novamente.";

    private MergePatchSupport() {
    }

    static ObjectNode merge(JsonMapper mapper, Object current, JsonNode patch) {
        if (!patch.isObject()) {
            throw new IllegalArgumentException("O corpo da alteração deve ser um objeto JSON");
        }
        JsonNode currentTree = mapper.valueToTree(current);
        return (ObjectNode) JsonMergePatch.apply(currentTree, patch);
    }

    static void requireUnchanged(JsonNode merged, String field, String currentValue) {
        JsonNode value = merged.path(field);
        if (!value.isString() || !currentValue.equals(value.stringValue())) {
            throw new IllegalArgumentException(
                "O campo " + field + " é o identificador do recurso e não pode ser alterado nem removido");
        }
    }
}
