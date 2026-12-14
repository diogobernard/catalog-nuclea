package com.nuclea.catalog.model.system;

import java.util.List;

public record PendingChoice(String component, String technology, List<String> availableVersions) {
    public PendingChoice {
        availableVersions = List.copyOf(availableVersions);
    }
}
