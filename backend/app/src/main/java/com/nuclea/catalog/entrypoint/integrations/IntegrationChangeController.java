package com.nuclea.catalog.entrypoint.integrations;

import com.nuclea.catalog.entrypoint.model.integrations.IntegrationResponse;
import com.nuclea.catalog.entrypoint.model.patch.IntegrationMergePatch;
import com.nuclea.catalog.entrypoint.model.patch.JsonMergePatch;
import com.nuclea.catalog.model.integration.Integration;
import com.nuclea.catalog.usecase.integration.DeleteIntegration;
import com.nuclea.catalog.usecase.integration.UpdateIntegration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@RestController
@RequestMapping("/integrations")
public class IntegrationChangeController {
    private final UpdateIntegration updateIntegration;
    private final DeleteIntegration deleteIntegration;
    private final JsonMapper mapper;

    public IntegrationChangeController(
            UpdateIntegration updateIntegration, DeleteIntegration deleteIntegration, JsonMapper mapper) {
        this.updateIntegration = updateIntegration;
        this.deleteIntegration = deleteIntegration;
        this.mapper = mapper;
    }

    @PatchMapping(value = "/{id}", consumes = {MediaType.APPLICATION_JSON_VALUE, JsonMergePatch.MEDIA_TYPE})
    public IntegrationResponse update(@PathVariable String id, @RequestBody JsonNode body) {
        Integration updated = updateIntegration.execute(id, new IntegrationMergePatch(mapper, body));
        return IntegrationResponse.fromDomain(updated);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        deleteIntegration.execute(id);
    }
}
