package com.nuclea.catalog.entrypoint.components;

import com.nuclea.catalog.entrypoint.model.UsagesResponse;
import com.nuclea.catalog.entrypoint.model.components.ComponentResponse;
import com.nuclea.catalog.exception.ComponentNotFoundException;
import com.nuclea.catalog.model.component.ComponentType;
import com.nuclea.catalog.usecase.component.FindComponent;
import com.nuclea.catalog.usecase.component.FindComponentUsages;
import com.nuclea.catalog.usecase.component.ListComponents;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/components")
public class ComponentController {
    private final ListComponents listComponents;
    private final FindComponent findComponent;
    private final FindComponentUsages findUsages;

    public ComponentController(ListComponents listComponents, FindComponent findComponent, FindComponentUsages findUsages) {
        this.listComponents = listComponents;
        this.findComponent = findComponent;
        this.findUsages = findUsages;
    }

    @GetMapping
    public List<ComponentResponse> list(@RequestParam(name = "type", required = false) String type) {
        ComponentType componentType = type == null ? null : ComponentType.fromValue(type);
        return listComponents.execute(componentType).stream().map(ComponentResponse::fromDomain).toList();
    }

    @GetMapping("/{name}")
    public ComponentResponse find(@PathVariable String name) {
        return findComponent.execute(name)
            .map(ComponentResponse::fromDomain)
            .orElseThrow(() -> new ComponentNotFoundException(name));
    }

    @GetMapping("/{name}/usages")
    public UsagesResponse usages(@PathVariable String name) {
        return UsagesResponse.fromDomain(findUsages.execute(name));
    }
}
