package com.nuclea.catalog.support;

import com.nuclea.catalog.model.component.ApplicationInfo;
import com.nuclea.catalog.model.component.CatalogComponent;
import com.nuclea.catalog.model.component.ComponentKind;
import com.nuclea.catalog.model.component.ComponentType;
import com.nuclea.catalog.model.component.ExternalInfo;
import com.nuclea.catalog.model.component.Language;
import com.nuclea.catalog.model.component.ResourceInfo;
import com.nuclea.catalog.model.component.StackItem;
import com.nuclea.catalog.model.dictionary.DictionaryCategory;
import com.nuclea.catalog.model.dictionary.DictionaryTerm;
import com.nuclea.catalog.model.product.Product;
import java.util.List;

public final class EntrypointFixtures {
    public static final String PRODUCT = "pcr";
    public static final String APPLICATION = "connector-cd-plugin";
    public static final String DATABASE = "db-firp-core";

    private EntrypointFixtures() {
    }

    public static Product aProduct() {
        return new Product(PRODUCT, "Pagamentos com Cartão", "pagamentos", "cartoes", true);
    }

    public static Product anInactiveProduct() {
        return new Product(PRODUCT, "Pagamentos com Cartão", "pagamentos", "cartoes", false);
    }

    public static CatalogComponent anApplication() {
        List<StackItem> stack = List.of(
            new StackItem.FixedVersion("jboss", "8"),
            new StackItem.AvailableVersions("atlante", List.of("1", "2", "3")));
        var info = new ApplicationInfo(new Language("java", "8"), stack);
        return new CatalogComponent(APPLICATION, ComponentType.APPLICATION, "Conector de crédito e débito", info);
    }

    public static CatalogComponent aDatabase() {
        var info = new ResourceInfo("postgres", ComponentKind.RELATIONAL, "16");
        return new CatalogComponent(DATABASE, ComponentType.DATABASE, "Base transacional do FIRP", info);
    }

    public static CatalogComponent aQueue() {
        var info = new ResourceInfo("kafka", ComponentKind.TOPIC, "3");
        return new CatalogComponent("topic-firp-events", ComponentType.MESSAGING, null, info);
    }

    public static CatalogComponent aPerson() {
        return new CatalogComponent("cliente", ComponentType.EXTERNAL, "Portador do cartão", new ExternalInfo(ComponentKind.PERSON));
    }

    public static DictionaryTerm aTerm() {
        return new DictionaryTerm(DictionaryCategory.TECHNOLOGY, "postgres", "PostgreSQL", List.of(), true);
    }
}
