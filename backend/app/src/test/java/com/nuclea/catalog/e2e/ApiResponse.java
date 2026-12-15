package com.nuclea.catalog.e2e;

import java.util.List;
import tools.jackson.databind.JsonNode;

public record ApiResponse(int status, String location, String contentType, JsonNode body) {
    public String text(String pointer) {
        return body.at(pointer).asString();
    }

    public boolean has(String pointer) {
        return !body.at(pointer).isMissingNode();
    }

    public List<String> texts(String pointer) {
        return body.at(pointer).valueStream().map(JsonNode::asString).toList();
    }

    public int size(String pointer) {
        return body.at(pointer).size();
    }

    public String code() {
        return text("/code");
    }
}
