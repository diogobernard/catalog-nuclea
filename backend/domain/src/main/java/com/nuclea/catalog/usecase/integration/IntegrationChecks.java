package com.nuclea.catalog.usecase.integration;

import com.nuclea.catalog.gateway.SaveDictionaryTermGateway;
import com.nuclea.catalog.model.dictionary.NewSynonym;
import com.nuclea.catalog.model.dictionary.Resolution;
import com.nuclea.catalog.model.integration.Integration;
import com.nuclea.catalog.usecase.validations.ControlledValueResolver;

public final class IntegrationChecks {
    private final IntegrationRules rules;
    private final ControlledValueResolver resolver;
    private final SaveDictionaryTermGateway terms;

    public IntegrationChecks(
            IntegrationRules rules, ControlledValueResolver resolver, SaveDictionaryTermGateway terms) {
        this.rules = rules;
        this.resolver = resolver;
        this.terms = terms;
    }

    PreparedIntegration prepare(Integration integration) {
        rules.require(integration);
        Resolution resolution = resolver.resolve(integration.controlledValues());
        return new PreparedIntegration(integration.withResolvedValues(resolution), resolution);
    }

    void registerSynonyms(Resolution resolution) {
        for (NewSynonym synonym : resolution.synonyms()) {
            terms.addSynonym(synonym.termId(), synonym.synonym());
        }
    }
}
