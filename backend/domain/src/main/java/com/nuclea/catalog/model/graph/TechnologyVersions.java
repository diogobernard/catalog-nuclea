package com.nuclea.catalog.model.graph;

import com.nuclea.catalog.model.component.ApplicationInfo;
import com.nuclea.catalog.model.component.CatalogComponent;
import com.nuclea.catalog.model.component.ExternalInfo;
import com.nuclea.catalog.model.component.ResourceInfo;
import com.nuclea.catalog.model.component.StackItem;
import com.nuclea.catalog.model.system.SystemComponent;
import java.util.ArrayList;
import java.util.List;

public final class TechnologyVersions {
    private TechnologyVersions() {
    }

    public static List<TechnologyVersion> of(CatalogComponent component, SystemComponent item) {
        return switch (component.info()) {
            case ApplicationInfo application -> ofApplication(application, item);
            case ResourceInfo resource -> List.of(fixed(resource.technology(), resource.version()));
            case ExternalInfo _ -> List.of();
        };
    }

    private static List<TechnologyVersion> ofApplication(ApplicationInfo application, SystemComponent item) {
        List<TechnologyVersion> technologies = new ArrayList<>();
        technologies.add(fixed(application.language().name(), application.language().version()));
        application.stack().forEach(stackItem -> technologies.add(ofStackItem(stackItem, item)));
        return List.copyOf(technologies);
    }

    private static TechnologyVersion ofStackItem(StackItem stackItem, SystemComponent item) {
        return switch (stackItem) {
            case StackItem.FixedVersion fixed -> fixed(fixed.name(), fixed.version());
            case StackItem.AvailableVersions variable -> chosen(variable.name(), item);
        };
    }

    private static TechnologyVersion chosen(String name, SystemComponent item) {
        String version = item == null ? null : item.chosen(name).orElse(null);
        return new TechnologyVersion(name, version, VersionSource.CHOSEN_IN_PRODUCT);
    }

    private static TechnologyVersion fixed(String name, String version) {
        return new TechnologyVersion(name, version, VersionSource.FIXED_IN_COMPONENT);
    }
}
