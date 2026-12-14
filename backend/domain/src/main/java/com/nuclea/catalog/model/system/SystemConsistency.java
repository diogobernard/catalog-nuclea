package com.nuclea.catalog.model.system;

import com.nuclea.catalog.exception.DuplicateSystemComponentException;
import com.nuclea.catalog.exception.MissingVersionChoiceException;
import com.nuclea.catalog.exception.UnknownComponentsException;
import com.nuclea.catalog.model.component.CatalogComponent;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

final class SystemConsistency {
    private SystemConsistency() {
    }

    static void require(ProductSystem system, List<CatalogComponent> found) {
        requireStructure(system, found);
        requireChoices(system, found);
    }

    static void requireStructure(ProductSystem system, List<CatalogComponent> found) {
        requireExisting(system, found);
        requireNoDuplicates(system);
    }

    static void requireChoices(ProductSystem system, List<CatalogComponent> found) {
        requireAvailableChoices(system, found);
        List<PendingChoice> pending = SystemChoices.pending(system, found);
        if (!pending.isEmpty()) {
            throw new MissingVersionChoiceException(pending);
        }
    }

    private static void requireExisting(ProductSystem system, List<CatalogComponent> found) {
        Set<String> existing = new HashSet<>();
        found.forEach(component -> existing.add(component.name()));
        List<String> missing = system.componentNames().stream().filter(name -> !existing.contains(name)).distinct().toList();
        if (!missing.isEmpty()) {
            throw new UnknownComponentsException(missing);
        }
    }

    private static void requireNoDuplicates(ProductSystem system) {
        Set<String> seen = new HashSet<>();
        List<String> repeated = system.componentNames().stream().filter(name -> !seen.add(name)).distinct().toList();
        if (!repeated.isEmpty()) {
            throw new DuplicateSystemComponentException(repeated);
        }
    }

    private static void requireAvailableChoices(ProductSystem system, List<CatalogComponent> found) {
        for (SystemComponent item : system.components()) {
            CatalogComponent catalog = SystemChoices.catalog(found, item.component()).orElseThrow();
            item.stack().forEach(choice -> catalog.availableItem(choice.name())
                .ifPresent(available -> available.requireAvailable(catalog.name(), choice.version())));
        }
    }
}
