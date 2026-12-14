package com.nuclea.catalog.entrypoint.components;

import com.nuclea.catalog.usecase.component.DeleteComponent;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/components")
public class ComponentDeletionController {
    private final DeleteComponent deleteComponent;

    public ComponentDeletionController(DeleteComponent deleteComponent) {
        this.deleteComponent = deleteComponent;
    }

    @DeleteMapping("/{name}")
    public ResponseEntity<Void> delete(@PathVariable String name) {
        deleteComponent.execute(name);
        return ResponseEntity.noContent().build();
    }
}
