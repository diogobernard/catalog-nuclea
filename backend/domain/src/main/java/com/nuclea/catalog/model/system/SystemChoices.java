package com.nuclea.catalog.model.system;

import com.nuclea.catalog.model.component.CatalogComponent;
import com.nuclea.catalog.model.component.StackItem;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

final class SystemChoices {
    private SystemChoices() {
    }

    static Optional<CatalogComponent> catalog(List<CatalogComponent> found, String name) {
        return found.stream().filter(component -> component.name().equals(name)).findFirst();
    }

    static List<PendingChoice> pending(ProductSystem system, List<CatalogComponent> found) {
        List<PendingChoice> pending = new ArrayList<>();
        for (SystemComponent item : system.components()) {
            catalog(found, item.component()).ifPresent(catalog -> pending.addAll(pendingOf(item, catalog)));
        }
        return List.copyOf(pending);
    }

    static ProductSystem withoutObsolete(ProductSystem system, List<CatalogComponent> found) {
        List<SystemComponent> cleaned = system.components().stream().map(item -> withoutObsolete(item, found)).toList();
        return new ProductSystem(system.product(), cleaned);
    }

    private static List<PendingChoice> pendingOf(SystemComponent item, CatalogComponent catalog) {
        return catalog.availableVersionItems().stream()
            .filter(available -> item.chosen(available.name()).isEmpty())
            .map(available -> new PendingChoice(catalog.name(), available.name(), available.versions()))
            .toList();
    }

    private static SystemComponent withoutObsolete(SystemComponent item, List<CatalogComponent> found) {
        return catalog(found, item.component())
            .map(catalog -> item.keepingChoices(variableTechnologies(catalog)))
            .orElse(item);
    }

    private static Set<String> variableTechnologies(CatalogComponent catalog) {
        return catalog.availableVersionItems().stream().map(StackItem::name).collect(Collectors.toSet());
    }
}
