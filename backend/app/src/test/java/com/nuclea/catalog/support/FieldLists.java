package com.nuclea.catalog.support;

import java.util.List;
import java.util.stream.Stream;
import org.springframework.restdocs.payload.FieldDescriptor;

public final class FieldLists {
    private FieldLists() {
    }

    public static List<FieldDescriptor> concat(List<FieldDescriptor> first, List<FieldDescriptor> second) {
        return Stream.concat(first.stream(), second.stream()).toList();
    }
}
