package com.nuclea.catalog.entrypoint.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.nuclea.catalog.model.system.PendingChoice;
import java.util.List;

public record PendingChoiceResponse(
        String component,
        String technology,
        @JsonProperty("available_versions") List<String> availableVersions) {

    public static PendingChoiceResponse fromDomain(PendingChoice choice) {
        return new PendingChoiceResponse(choice.component(), choice.technology(), choice.availableVersions());
    }
}
