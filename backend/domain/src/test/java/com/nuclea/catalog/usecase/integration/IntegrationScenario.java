package com.nuclea.catalog.usecase.integration;

import static com.nuclea.catalog.support.CatalogFixtures.QUEUE;
import static com.nuclea.catalog.support.CatalogFixtures.aProduct;
import static com.nuclea.catalog.support.CatalogFixtures.aQueue;
import static com.nuclea.catalog.support.CatalogFixtures.protocol;
import static com.nuclea.catalog.support.Fixtures.APPLICATION;
import static com.nuclea.catalog.support.Fixtures.DATABASE;
import static com.nuclea.catalog.support.Fixtures.PRODUCT;
import static com.nuclea.catalog.support.Fixtures.aDatabase;
import static com.nuclea.catalog.support.Fixtures.aSystem;
import static com.nuclea.catalog.support.Fixtures.anApplication;
import static com.nuclea.catalog.support.Fixtures.chosen;

import com.nuclea.catalog.model.system.SystemComponent;
import com.nuclea.catalog.support.InMemoryCatalog;
import com.nuclea.catalog.usecase.validations.ControlledValueResolver;
import java.util.List;

final class IntegrationScenario {
    final InMemoryCatalog catalog = new InMemoryCatalog();
    final IntegrationChecks checks;

    IntegrationScenario() {
        catalog.products.put(PRODUCT, aProduct());
        catalog.components.put(APPLICATION, anApplication());
        catalog.components.put(DATABASE, aDatabase());
        catalog.components.put(QUEUE, aQueue());
        catalog.systems.put(PRODUCT, aSystem(
            chosen(APPLICATION, "2"),
            new SystemComponent(DATABASE, null, List.of()),
            new SystemComponent(QUEUE, null, List.of())));
        catalog.terms.add(protocol("jdbc"));
        catalog.terms.add(protocol("amqp"));
        var rules = new IntegrationRules(catalog.productGateway(), catalog.systemGateway(), catalog.componentGateway());
        var resolver = new ControlledValueResolver(catalog.dictionaryGateway());
        checks = new IntegrationChecks(rules, resolver, catalog.dictionaryGateway());
    }
}
