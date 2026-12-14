package com.nuclea.catalog.support;

import com.nuclea.catalog.exception.ProductNameInUseException;
import com.nuclea.catalog.gateway.FindProductGateway;
import com.nuclea.catalog.gateway.SaveProductGateway;
import com.nuclea.catalog.model.product.Product;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public final class FakeProducts implements FindProductGateway, SaveProductGateway {
    private final List<Product> products = new ArrayList<>();
    private final List<Product[]> updates = new ArrayList<>();
    private final List<String> events;

    public FakeProducts(List<String> events, Product... initial) {
        this.events = events;
        products.addAll(List.of(initial));
    }

    public static FakeProducts of(Product... initial) {
        return new FakeProducts(new ArrayList<>(), initial);
    }

    public List<Product> products() {
        return List.copyOf(products);
    }

    public List<Product[]> updates() {
        return List.copyOf(updates);
    }

    @Override
    public Optional<Product> findByName(String name) {
        return products.stream().filter(product -> product.name().equals(name)).findFirst();
    }

    @Override
    public List<Product> list(boolean includeInactive) {
        return products.stream()
            .filter(product -> includeInactive || product.active())
            .sorted(Comparator.comparing(Product::name))
            .toList();
    }

    @Override
    public Product insert(Product product) {
        if (findByName(product.name()).isPresent()) {
            throw new ProductNameInUseException(product.name());
        }
        events.add("produto:" + product.name());
        products.add(product);
        return product;
    }

    @Override
    public void update(Product previous, Product updated) {
        events.add("atualiza:" + updated.name());
        updates.add(new Product[] {previous, updated});
        products.set(products.indexOf(previous), updated);
    }
}
