package com.nuclea.catalog.usecase.component;

import com.nuclea.catalog.exception.ComponentNameInUseException;
import com.nuclea.catalog.gateway.FindComponentsGateway;
import com.nuclea.catalog.gateway.SaveComponentGateway;
import com.nuclea.catalog.model.component.CatalogComponent;
import com.nuclea.catalog.model.dictionary.Resolution;
import com.nuclea.catalog.usecase.validations.ControlledValueResolver;
import com.nuclea.catalog.usecase.validations.SynonymRecorder;

public final class CreateComponentUseCase implements CreateComponent {
    private final FindComponentsGateway finder;
    private final SaveComponentGateway saver;
    private final ControlledValueResolver resolver;
    private final SynonymRecorder synonyms;

    public CreateComponentUseCase(
            FindComponentsGateway finder,
            SaveComponentGateway saver,
            ControlledValueResolver resolver,
            SynonymRecorder synonyms) {
        this.finder = finder;
        this.saver = saver;
        this.resolver = resolver;
        this.synonyms = synonyms;
    }

    @Override
    public CatalogComponent execute(CatalogComponent component) {
        if (finder.findByName(component.name()).isPresent()) {
            throw new ComponentNameInUseException(component.name());
        }
        Resolution resolution = resolver.resolve(component.controlledValues());
        CatalogComponent saved = saver.insert(component.withResolvedValues(resolution));
        synonyms.record(resolution.synonyms());
        return saved;
    }
}
