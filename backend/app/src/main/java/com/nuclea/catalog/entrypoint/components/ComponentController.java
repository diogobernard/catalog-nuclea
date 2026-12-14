package com.nuclea.catalog.entrypoint.components;

import com.nuclea.catalog.entrypoint.model.UsagesResponse;
import com.nuclea.catalog.entrypoint.model.components.ComponentMergePatch;
import com.nuclea.catalog.entrypoint.model.components.ComponentRequest;
import com.nuclea.catalog.entrypoint.model.components.ComponentResponse;
import com.nuclea.catalog.entrypoint.model.patch.JsonMergePatch;
import com.nuclea.catalog.entrypoint.model.patch.PatchContext;
import com.nuclea.catalog.exception.ComponentNotFoundException;
import com.nuclea.catalog.model.component.ComponentType;
import com.nuclea.catalog.usecase.component.CreateComponent;
import com.nuclea.catalog.usecase.component.DeleteComponent;
import com.nuclea.catalog.usecase.component.FindComponent;
import com.nuclea.catalog.usecase.component.FindComponentUsages;
import com.nuclea.catalog.usecase.component.ListComponents;
import com.nuclea.catalog.usecase.component.UpdateComponent;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping("/components")
public class ComponentController {
    private static final String COMPONENTS_PATH = "/components/";

    private final CreateComponent createComponent;
    private final ListComponents listComponents;
    private final FindComponent findComponent;
    private final UpdateComponent updateComponent;
    private final DeleteComponent deleteComponent;
    private final FindComponentUsages findUsages;
    private final PatchContext patchContext;

    public ComponentController(
            CreateComponent createComponent,
            ListComponents listComponents,
            FindComponent findComponent,
            UpdateComponent updateComponent,
            DeleteComponent deleteComponent,
            FindComponentUsages findUsages,
            PatchContext patchContext) {
        this.createComponent = createComponent;
        this.listComponents = listComponents;
        this.findComponent = findComponent;
        this.updateComponent = updateComponent;
        this.deleteComponent = deleteComponent;
        this.findUsages = findUsages;
        this.patchContext = patchContext;
    }

    @GetMapping
    public List<ComponentResponse> list(@RequestParam(name = "type", required = false) String type) {
        ComponentType componentType = type == null ? null : ComponentType.fromValue(type);
        return listComponents.execute(componentType).stream().map(ComponentResponse::fromDomain).toList();
    }

    @PostMapping
    public ResponseEntity<ComponentResponse> create(@Valid @RequestBody ComponentRequest request) {
        ComponentResponse body = ComponentResponse.fromDomain(createComponent.execute(request.toDomain()));
        return ResponseEntity.created(URI.create(COMPONENTS_PATH + body.name())).body(body);
    }

    @GetMapping("/{name}")
    public ComponentResponse find(@PathVariable String name) {
        return findComponent.execute(name)
            .map(ComponentResponse::fromDomain)
            .orElseThrow(() -> new ComponentNotFoundException(name));
    }

    @PatchMapping(path = "/{name}", consumes = {JsonMergePatch.MEDIA_TYPE, MediaType.APPLICATION_JSON_VALUE})
    public ComponentResponse update(@PathVariable String name, @RequestBody JsonNode body) {
        var patch = new ComponentMergePatch(body, patchContext);
        return ComponentResponse.fromDomain(updateComponent.execute(name, patch));
    }

    @DeleteMapping("/{name}")
    public ResponseEntity<Void> delete(@PathVariable String name) {
        deleteComponent.execute(name);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{name}/usages")
    public UsagesResponse usages(@PathVariable String name) {
        return UsagesResponse.fromDomain(findUsages.execute(name));
    }
}
