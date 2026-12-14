package com.nuclea.catalog.model.component;

import com.nuclea.catalog.model.Texts;
import com.nuclea.catalog.model.dictionary.ControlledValue;
import com.nuclea.catalog.model.dictionary.Resolution;
import com.nuclea.catalog.model.system.ProductSystem;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

public record CatalogComponent(String name, ComponentType type, String description, ComponentInfo info) {
    private static final Pattern NAME_FORMAT = Pattern.compile("^[a-z0-9][a-z0-9._-]*$");

    public CatalogComponent {
        if (name == null || !NAME_FORMAT.matcher(name).matches()) {
            throw new IllegalArgumentException(
                "O nome do componente \"" + name + "\" deve começar com letra minúscula ou número "
                    + "e usar apenas letras minúsculas, números, ponto, hífen e sublinhado");
        }
        Objects.requireNonNull(type, "O tipo do componente é obrigatório");
        Objects.requireNonNull(info, "As informações (info) do componente são obrigatórias");
        if (info.type() != type) {
            throw new IllegalArgumentException(
                "As informações enviadas correspondem ao tipo " + info.type().value()
                    + ", e não ao tipo " + type.value());
        }
        description = Texts.blankToNull(description);
    }

    public List<ControlledValue> controlledValues() {
        return info.controlledValues();
    }

    public CatalogComponent withResolvedValues(Resolution resolution) {
        return new CatalogComponent(name, type, description, info.withResolvedValues(resolution));
    }

    public List<StackItem.AvailableVersions> availableVersionItems() {
        return info.stack().stream()
            .filter(StackItem.AvailableVersions.class::isInstance)
            .map(StackItem.AvailableVersions.class::cast)
            .toList();
    }

    public Optional<StackItem.AvailableVersions> availableItem(String technology) {
        return availableVersionItems().stream().filter(item -> item.name().equals(technology)).findFirst();
    }

    public StackChanges stackChanges(CatalogComponent previous) {
        return StackComparison.compare(previous.info().stack(), info.stack());
    }

    public List<RemovedChoice> removedChosenVersions(CatalogComponent previous, List<ProductSystem> systems) {
        return ChosenVersionRemovals.find(previous, this, systems);
    }
}
