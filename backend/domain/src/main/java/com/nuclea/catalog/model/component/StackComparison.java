package com.nuclea.catalog.model.component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

final class StackComparison {
    private StackComparison() {
    }

    static StackChanges compare(List<StackItem> previous, List<StackItem> current) {
        Map<String, StackItem> previousByName = byName(previous);
        Map<String, StackItem> currentByName = byName(current);
        List<StackItem> added = current.stream().filter(item -> !previousByName.containsKey(item.name())).toList();
        List<StackItem> removed = previous.stream().filter(item -> !currentByName.containsKey(item.name())).toList();
        List<StackChange> changed = current.stream()
            .filter(item -> previousByName.containsKey(item.name()))
            .filter(item -> !item.equals(previousByName.get(item.name())))
            .map(item -> new StackChange(previousByName.get(item.name()), item))
            .toList();
        return new StackChanges(added, removed, changed);
    }

    private static Map<String, StackItem> byName(List<StackItem> items) {
        return items.stream().collect(Collectors.toMap(StackItem::name, Function.identity()));
    }
}
