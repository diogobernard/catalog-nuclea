package com.nuclea.catalog.support;

import com.nuclea.catalog.model.component.CatalogComponent;
import com.nuclea.catalog.model.component.ComponentKind;
import com.nuclea.catalog.model.component.ComponentType;
import com.nuclea.catalog.model.component.ResourceInfo;
import com.nuclea.catalog.model.dictionary.DictionaryCategory;
import com.nuclea.catalog.model.dictionary.DictionaryTerm;
import com.nuclea.catalog.model.integration.Integration;
import com.nuclea.catalog.model.integration.IntegrationMode;
import com.nuclea.catalog.model.integration.Permission;
import com.nuclea.catalog.model.product.Product;

public final class CatalogFixtures {
    public static final String QUEUE = "queue-firp-events";

    private CatalogFixtures() {
    }

    public static CatalogComponent anApplicationNamed(String name) {
        var base = Fixtures.anApplication();
        return new CatalogComponent(name, ComponentType.APPLICATION, base.description(), base.info());
    }

    public static Product aProduct() {
        return new Product(Fixtures.PRODUCT, "Pagamentos com Cartão", "pagamentos", "cartoes", true);
    }

    public static Product anInactiveProduct() {
        return new Product(Fixtures.PRODUCT, "Pagamentos com Cartão", "pagamentos", "cartoes", false);
    }

    public static CatalogComponent aQueue() {
        var info = new ResourceInfo("rabbitmq", ComponentKind.QUEUE, "3");
        return new CatalogComponent(QUEUE, ComponentType.MESSAGING, null, info);
    }

    public static Integration anIntegration() {
        return new Integration(
            "id-1",
            Fixtures.PRODUCT,
            Fixtures.APPLICATION,
            Fixtures.DATABASE,
            IntegrationMode.SYNC,
            "jdbc",
            Permission.WRITE,
            "Grava as transações");
    }

    public static Integration anIntegrationWithProtocol(String protocol) {
        var base = anIntegration();
        return new Integration(
            null, base.product(), base.originId(), base.destinationId(), base.mode(), protocol, base.permission(), null);
    }

    public static Integration anIntegrationTo(String destination, Permission permission) {
        return new Integration(
            null, Fixtures.PRODUCT, Fixtures.APPLICATION, destination, IntegrationMode.ASYNC, "amqp", permission, null);
    }

    public static DictionaryTerm protocol(String key) {
        return DictionaryTerm.newTerm(DictionaryCategory.PROTOCOL, key, key.toUpperCase());
    }

    public static DictionaryTerm technology(DictionaryCategory category, String key) {
        return DictionaryTerm.newTerm(category, key, key);
    }
}
