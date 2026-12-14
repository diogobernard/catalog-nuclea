package com.nuclea.catalog.model.component;

import com.nuclea.catalog.model.system.ProductSystem;
import java.util.ArrayList;
import java.util.List;

final class ChosenVersionRemovals {
    private final String component;
    private final List<ProductSystem> systems;

    private ChosenVersionRemovals(String component, List<ProductSystem> systems) {
        this.component = component;
        this.systems = systems;
    }

    static List<RemovedChoice> find(CatalogComponent previous, CatalogComponent updated, List<ProductSystem> systems) {
        ChosenVersionRemovals removals = new ChosenVersionRemovals(previous.name(), systems);
        List<RemovedChoice> removed = new ArrayList<>();
        for (StackItem.AvailableVersions before : previous.availableVersionItems()) {
            updated.availableItem(before.name())
                .ifPresent(after -> removed.addAll(removals.removedVersions(before, after)));
        }
        return List.copyOf(removed);
    }

    private List<RemovedChoice> removedVersions(StackItem.AvailableVersions before, StackItem.AvailableVersions after) {
        return before.versions().stream()
            .filter(version -> !after.versions().contains(version))
            .map(version -> new RemovedChoice(before.name(), version, choosers(before.name(), version)))
            .filter(RemovedChoice::isChosen)
            .toList();
    }

    private List<String> choosers(String technology, String version) {
        return systems.stream()
            .filter(system -> system.chosenVersion(component, technology).filter(version::equals).isPresent())
            .map(ProductSystem::product)
            .sorted()
            .toList();
    }
}
