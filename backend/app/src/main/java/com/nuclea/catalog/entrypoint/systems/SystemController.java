package com.nuclea.catalog.entrypoint.systems;

import com.nuclea.catalog.entrypoint.model.systems.SystemRequest;
import com.nuclea.catalog.entrypoint.model.systems.SystemResponse;
import com.nuclea.catalog.exception.SystemNotFoundException;
import com.nuclea.catalog.model.system.ProductSystem;
import com.nuclea.catalog.usecase.system.CreateSystem;
import com.nuclea.catalog.usecase.system.FindSystem;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/systems")
public class SystemController {
    private static final String SYSTEM_PATH = "/systems/{product}";

    private final CreateSystem createSystem;
    private final FindSystem findSystem;

    public SystemController(CreateSystem createSystem, FindSystem findSystem) {
        this.createSystem = createSystem;
        this.findSystem = findSystem;
    }

    @PostMapping
    public ResponseEntity<SystemResponse> create(@Valid @RequestBody SystemRequest request) {
        ProductSystem created = createSystem.execute(request.toDomain());
        URI location = UriComponentsBuilder.fromPath(SYSTEM_PATH).build(created.product());
        return ResponseEntity.created(location).body(SystemResponse.fromDomain(created));
    }

    @GetMapping("/{product}")
    public SystemResponse find(@PathVariable String product) {
        return findSystem.execute(product)
            .map(SystemResponse::fromDomain)
            .orElseThrow(() -> new SystemNotFoundException(product));
    }
}
