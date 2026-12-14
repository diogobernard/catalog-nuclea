package com.nuclea.catalog.entrypoint.model.integrations;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.nuclea.catalog.model.integration.Integration;
import com.nuclea.catalog.model.integration.IntegrationMode;
import com.nuclea.catalog.model.integration.Permission;
import jakarta.validation.constraints.NotBlank;

@JsonIgnoreProperties(ignoreUnknown = true)
public record IntegrationRequest(
        @NotBlank String product,
        @NotBlank @JsonProperty("origin_id") String originId,
        @NotBlank @JsonProperty("destination_id") String destinationId,
        @NotBlank String mode,
        @NotBlank String protocol,
        String permission,
        String description) {

    public Integration toDomain() {
        return new Integration(
            null,
            product,
            originId,
            destinationId,
            IntegrationMode.fromValue(mode),
            protocol,
            permission == null ? null : Permission.fromValue(permission),
            description);
    }
}
