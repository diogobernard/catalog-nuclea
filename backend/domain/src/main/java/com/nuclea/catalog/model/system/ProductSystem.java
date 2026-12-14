package com.nuclea.catalog.model.system;

import com.nuclea.catalog.exception.IntegrationOutsideProductException;
import com.nuclea.catalog.model.Texts;
import com.nuclea.catalog.model.component.CatalogComponent;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

public record ProductSystem(String product, List<SystemComponent> components) {
    public ProductSystem {
        Texts.requireText(product, "O produto");
        components = List.copyOf(Objects.requireNonNullElse(components, List.of()));
    }

    public List<String> componentNames() {
        return components.stream().map(SystemComponent::component).toList();
    }

    public boolean contains(String name) {
        return find(name).isPresent();
    }

    public Optional<SystemComponent> find(String name) {
        return components.stream().filter(item -> item.component().equals(name)).findFirst();
    }

    public Optional<String> chosenVersion(String component, String technology) {
        return find(component).flatMap(item -> item.chosen(technology));
    }

    public void requireConsistentWith(List<CatalogComponent> found) {
        SystemConsistency.require(this, found);
    }

    public void requireStructureWith(List<CatalogComponent> found) {
        SystemConsistency.requireStructure(this, found);
    }

    public void requireChoicesWith(List<CatalogComponent> found) {
        SystemConsistency.requireChoices(this, found);
    }

    public List<PendingChoice> pendingChoices(List<CatalogComponent> found) {
        return SystemChoices.pending(this, found);
    }

    public ProductSystem withoutObsoleteChoices(List<CatalogComponent> found) {
        return SystemChoices.withoutObsolete(this, found);
    }

    public List<String> removedComponents(ProductSystem previous) {
        Set<String> current = Set.copyOf(componentNames());
        return previous.componentNames().stream().filter(name -> !current.contains(name)).toList();
    }

    public void requireContains(String originId, String destinationId) {
        List<String> missing = Stream.of(originId, destinationId)
            .filter(name -> !contains(name))
            .distinct()
            .toList();
        if (!missing.isEmpty()) {
            throw new IntegrationOutsideProductException(product, missing);
        }
    }
}
