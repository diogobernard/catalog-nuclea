package com.nuclea.catalog.support;

import com.nuclea.catalog.exception.ComponentNameInUseException;
import com.nuclea.catalog.gateway.DeleteComponentGateway;
import com.nuclea.catalog.gateway.FindComponentsGateway;
import com.nuclea.catalog.gateway.SaveComponentGateway;
import com.nuclea.catalog.model.component.CatalogComponent;
import com.nuclea.catalog.model.component.ComponentType;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public final class FakeComponents implements FindComponentsGateway, SaveComponentGateway, DeleteComponentGateway {
    private final List<CatalogComponent> components = new ArrayList<>();
    private final List<CatalogComponent[]> updates = new ArrayList<>();
    private final List<String> deleted = new ArrayList<>();
    private final List<String> events;

    public FakeComponents(List<String> events, CatalogComponent... initial) {
        this.events = events;
        components.addAll(List.of(initial));
    }

    public static FakeComponents of(CatalogComponent... initial) {
        return new FakeComponents(new ArrayList<>(), initial);
    }

    public List<CatalogComponent> components() {
        return List.copyOf(components);
    }

    public List<CatalogComponent[]> updates() {
        return List.copyOf(updates);
    }

    public List<String> deleted() {
        return List.copyOf(deleted);
    }

    @Override
    public Optional<CatalogComponent> findByName(String name) {
        return components.stream().filter(component -> component.name().equals(name)).findFirst();
    }

    @Override
    public List<CatalogComponent> findByNames(Collection<String> names) {
        return components.stream().filter(component -> names.contains(component.name())).toList();
    }

    @Override
    public List<CatalogComponent> list(ComponentType typeOrNull) {
        return components.stream()
            .filter(component -> typeOrNull == null || component.type() == typeOrNull)
            .sorted(Comparator.comparing(CatalogComponent::name))
            .toList();
    }

    @Override
    public CatalogComponent insert(CatalogComponent component) {
        if (findByName(component.name()).isPresent()) {
            throw new ComponentNameInUseException(component.name());
        }
        events.add("componente:" + component.name());
        components.add(component);
        return component;
    }

    @Override
    public void update(CatalogComponent previous, CatalogComponent updated) {
        events.add("atualiza:" + updated.name());
        updates.add(new CatalogComponent[] {previous, updated});
        components.set(components.indexOf(previous), updated);
    }

    @Override
    public void delete(String name) {
        deleted.add(name);
        components.removeIf(component -> component.name().equals(name));
    }
}
