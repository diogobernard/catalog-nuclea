package com.nuclea.catalog.exception;

import java.util.List;

public class ChosenVersionInUseException extends RuntimeException {
    private final String technology;
    private final String version;
    private final transient List<String> products;

    public ChosenVersionInUseException(String technology, String version, List<String> products) {
        super("A versão " + version + " do " + technology + " foi escolhida pelos produtos "
            + String.join(", ", products) + ". Mantenha a versão disponível ou altere a escolha desses produtos antes de removê-la.");
        this.technology = technology;
        this.version = version;
        this.products = List.copyOf(products);
    }

    public String technology() {
        return technology;
    }

    public String version() {
        return version;
    }

    public List<String> products() {
        return products;
    }
}
