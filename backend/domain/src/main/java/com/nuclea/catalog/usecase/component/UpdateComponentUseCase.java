package com.nuclea.catalog.usecase.component;

import com.nuclea.catalog.exception.ChosenVersionInUseException;
import com.nuclea.catalog.exception.ComponentNotFoundException;
import com.nuclea.catalog.gateway.FindComponentsGateway;
import com.nuclea.catalog.gateway.FindSystemGateway;
import com.nuclea.catalog.gateway.SaveComponentGateway;
import com.nuclea.catalog.model.component.CatalogComponent;
import com.nuclea.catalog.model.component.RemovedChoice;
import com.nuclea.catalog.model.dictionary.Resolution;
import com.nuclea.catalog.usecase.validations.ControlledValueResolver;
import com.nuclea.catalog.usecase.validations.SynonymRecorder;
import java.util.List;

public final class UpdateComponentUseCase implements UpdateComponent {
    private final FindComponentsGateway finder;
    private final SaveComponentGateway saver;
    private final FindSystemGateway systems;
    private final ControlledValueResolver resolver;
    private final SynonymRecorder synonyms;

    public UpdateComponentUseCase(
            FindComponentsGateway finder,
            SaveComponentGateway saver,
            FindSystemGateway systems,
            ControlledValueResolver resolver,
            SynonymRecorder synonyms) {
        this.finder = finder;
        this.saver = saver;
        this.systems = systems;
        this.resolver = resolver;
        this.synonyms = synonyms;
    }

    @Override
    public CatalogComponent execute(String name, ComponentPatch patch) {
        CatalogComponent current = finder.findByName(name).orElseThrow(() -> new ComponentNotFoundException(name));
        CatalogComponent patched = patch.applyTo(current);
        Resolution resolution = resolver.resolve(patched.controlledValues());
        CatalogComponent updated = patched.withResolvedValues(resolution);
        if (updated.equals(current)) {
            return current;
        }
        requireChosenVersionsKept(current, updated);
        saver.update(current, updated);
        synonyms.record(resolution.synonyms());
        return updated;
    }

    private void requireChosenVersionsKept(CatalogComponent current, CatalogComponent updated) {
        List<RemovedChoice> removed = updated.removedChosenVersions(current, systems.findByComponent(current.name()));
        if (!removed.isEmpty()) {
            RemovedChoice first = removed.getFirst();
            throw new ChosenVersionInUseException(first.technology(), first.version(), first.products());
        }
    }
}
