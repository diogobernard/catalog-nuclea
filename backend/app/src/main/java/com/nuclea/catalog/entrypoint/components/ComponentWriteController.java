package com.nuclea.catalog.entrypoint.components;

import com.nuclea.catalog.entrypoint.model.components.ComponentMergePatch;
import com.nuclea.catalog.entrypoint.model.components.ComponentRequest;
import com.nuclea.catalog.entrypoint.model.components.ComponentResponse;
import com.nuclea.catalog.entrypoint.model.patch.JsonMergePatch;
import com.nuclea.catalog.entrypoint.model.patch.PatchContext;
import com.nuclea.catalog.usecase.component.CreateComponent;
import com.nuclea.catalog.usecase.component.UpdateComponent;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping("/components")
public class ComponentWriteController {
    private static final String COMPONENTS_PATH = "/components/";

    private final CreateComponent createComponent;
    private final UpdateComponent updateComponent;
    private final PatchContext patchContext;

    public ComponentWriteController(CreateComponent createComponent, UpdateComponent updateComponent, PatchContext patchContext) {
        this.createComponent = createComponent;
        this.updateComponent = updateComponent;
        this.patchContext = patchContext;
    }

    @PostMapping
    public ResponseEntity<ComponentResponse> create(@Valid @RequestBody ComponentRequest request) {
        ComponentResponse body = ComponentResponse.fromDomain(createComponent.execute(request.toDomain()));
        return ResponseEntity.created(URI.create(COMPONENTS_PATH + body.name())).body(body);
    }

    @PatchMapping(path = "/{name}", consumes = {JsonMergePatch.MEDIA_TYPE, MediaType.APPLICATION_JSON_VALUE})
    public ComponentResponse update(@PathVariable String name, @RequestBody JsonNode body) {
        var patch = new ComponentMergePatch(body, patchContext);
        return ComponentResponse.fromDomain(updateComponent.execute(name, patch));
    }
}
