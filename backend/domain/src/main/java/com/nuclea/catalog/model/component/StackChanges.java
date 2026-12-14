package com.nuclea.catalog.model.component;

import java.util.List;

public record StackChanges(List<StackItem> added, List<StackItem> removed, List<StackChange> changed) {
    public StackChanges {
        added = List.copyOf(added);
        removed = List.copyOf(removed);
        changed = List.copyOf(changed);
    }
}
