package com.nuclea.catalog.model.graph;

import com.nuclea.catalog.model.component.ApplicationInfo;
import com.nuclea.catalog.model.component.ComponentInfo;
import com.nuclea.catalog.model.component.ComponentKind;
import com.nuclea.catalog.model.component.ExternalInfo;
import com.nuclea.catalog.model.component.ResourceInfo;

final class ComponentKinds {
    private ComponentKinds() {
    }

    static ComponentKind of(ComponentInfo info) {
        return switch (info) {
            case ApplicationInfo _ -> null;
            case ResourceInfo resource -> resource.kind();
            case ExternalInfo external -> external.kind();
        };
    }
}
