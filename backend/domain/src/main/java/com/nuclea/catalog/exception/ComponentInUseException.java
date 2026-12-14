package com.nuclea.catalog.exception;

import com.nuclea.catalog.model.component.ComponentUsages;
import com.nuclea.catalog.model.component.ProductRef;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ComponentInUseException extends RuntimeException {
    private final transient ComponentUsages usages;

    public ComponentInUseException(ComponentUsages usages) {
        super(message(usages));
        this.usages = usages;
    }

    public ComponentUsages usages() {
        return usages;
    }

    private static String message(ComponentUsages usages) {
        List<String> users = new ArrayList<>();
        if (!usages.products().isEmpty()) {
            users.add(productsText(usages.products()));
        }
        if (!usages.integrations().isEmpty()) {
            users.add(integrationsText(usages.integrations().size()));
        }
        return "O componente " + usages.component() + " é usado " + String.join(" e ", users)
            + ". Remova-o do sistema e exclua as integrações antes de excluí-lo.";
    }

    private static String productsText(List<ProductRef> products) {
        String names = products.stream().map(ProductRef::name).collect(Collectors.joining(", "));
        return (products.size() == 1 ? "pelo produto " : "pelos produtos ") + names;
    }

    private static String integrationsText(int count) {
        return "por " + count + (count == 1 ? " integração" : " integrações");
    }
}
