package com.nuclea.catalog.entrypoint.integrations;

import com.nuclea.catalog.entrypoint.model.integrations.IntegrationRequest;
import com.nuclea.catalog.entrypoint.model.integrations.IntegrationResponse;
import com.nuclea.catalog.exception.IntegrationNotFoundException;
import com.nuclea.catalog.model.integration.Integration;
import com.nuclea.catalog.usecase.integration.CreateIntegration;
import com.nuclea.catalog.usecase.integration.FindIntegration;
import com.nuclea.catalog.usecase.integration.ListIntegrations;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/integrations")
public class IntegrationController {
    private static final String INTEGRATION_PATH = "/integrations/{id}";

    private final ListIntegrations listIntegrations;
    private final CreateIntegration createIntegration;
    private final FindIntegration findIntegration;

    public IntegrationController(
            ListIntegrations listIntegrations, CreateIntegration createIntegration, FindIntegration findIntegration) {
        this.listIntegrations = listIntegrations;
        this.createIntegration = createIntegration;
        this.findIntegration = findIntegration;
    }

    @GetMapping
    public List<IntegrationResponse> list(@RequestParam String product) {
        return listIntegrations.execute(product).stream().map(IntegrationResponse::fromDomain).toList();
    }

    @PostMapping
    public ResponseEntity<IntegrationResponse> create(@Valid @RequestBody IntegrationRequest request) {
        Integration created = createIntegration.execute(request.toDomain());
        URI location = UriComponentsBuilder.fromPath(INTEGRATION_PATH).build(created.id());
        return ResponseEntity.created(location).body(IntegrationResponse.fromDomain(created));
    }

    @GetMapping("/{id}")
    public IntegrationResponse find(@PathVariable String id) {
        return findIntegration.execute(id)
            .map(IntegrationResponse::fromDomain)
            .orElseThrow(() -> new IntegrationNotFoundException(id));
    }
}
