package com.nuclea.catalog.support;

import com.nuclea.catalog.model.component.ApplicationInfo;
import com.nuclea.catalog.model.component.CatalogComponent;
import com.nuclea.catalog.model.component.ComponentKind;
import com.nuclea.catalog.model.component.ComponentType;
import com.nuclea.catalog.model.component.ExternalInfo;
import com.nuclea.catalog.model.component.Language;
import com.nuclea.catalog.model.component.ResourceInfo;
import com.nuclea.catalog.model.component.StackItem;
import com.nuclea.catalog.model.system.ChosenVersion;
import com.nuclea.catalog.model.system.ProductSystem;
import com.nuclea.catalog.model.system.SystemComponent;
import java.util.List;

public final class Fixtures {
    public static final String PRODUCT = "pcr";
    public static final String APPLICATION = "connector-cd-plugin";
    public static final String DATABASE = "db-firp-core";

    private Fixtures() {
    }

    public static StackItem jboss() {
        return new StackItem.FixedVersion("jboss", "8");
    }

    public static StackItem.AvailableVersions atlante(String... versions) {
        return new StackItem.AvailableVersions("atlante", List.of(versions));
    }

    public static CatalogComponent anApplication() {
        return anApplicationWith(jboss(), atlante("1", "2", "3"));
    }

    public static CatalogComponent anApplicationWith(StackItem... stack) {
        var info = new ApplicationInfo(new Language("java", "8"), List.of(stack));
        return new CatalogComponent(APPLICATION, ComponentType.APPLICATION, "Conector", info);
    }

    public static CatalogComponent aDatabase() {
        var info = new ResourceInfo("postgres", ComponentKind.RELATIONAL, "16");
        return new CatalogComponent(DATABASE, ComponentType.DATABASE, null, info);
    }

    public static CatalogComponent aPerson() {
        return new CatalogComponent("cliente", ComponentType.EXTERNAL, null, new ExternalInfo(ComponentKind.PERSON));
    }

    public static SystemComponent chosen(String component, String atlanteVersion) {
        return new SystemComponent(component, "3", List.of(new ChosenVersion("atlante", atlanteVersion)));
    }

    public static ProductSystem aSystem(SystemComponent... items) {
        return new ProductSystem(PRODUCT, List.of(items));
    }
}
