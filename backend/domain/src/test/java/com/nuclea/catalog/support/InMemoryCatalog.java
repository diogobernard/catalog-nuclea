package com.nuclea.catalog.support;

import com.nuclea.catalog.exception.DuplicateIntegrationException;
import com.nuclea.catalog.exception.SystemAlreadyExistsException;
import com.nuclea.catalog.gateway.DeleteIntegrationGateway;
import com.nuclea.catalog.gateway.FindComponentsGateway;
import com.nuclea.catalog.gateway.FindDictionaryTermGateway;
import com.nuclea.catalog.gateway.FindIntegrationsGateway;
import com.nuclea.catalog.gateway.FindProductGateway;
import com.nuclea.catalog.gateway.FindSystemGateway;
import com.nuclea.catalog.gateway.SaveDictionaryTermGateway;
import com.nuclea.catalog.gateway.SaveIntegrationGateway;
import com.nuclea.catalog.gateway.SaveSystemGateway;
import com.nuclea.catalog.gateway.SearchCatalogGateway;
import com.nuclea.catalog.model.component.CatalogComponent;
import com.nuclea.catalog.model.component.ComponentType;
import com.nuclea.catalog.model.dictionary.DictionaryCategory;
import com.nuclea.catalog.model.dictionary.DictionaryTerm;
import com.nuclea.catalog.model.dictionary.MatchPrefix;
import com.nuclea.catalog.model.dictionary.Synonym;
import com.nuclea.catalog.model.integration.Integration;
import com.nuclea.catalog.model.integration.IntegrationKey;
import com.nuclea.catalog.model.product.Product;
import com.nuclea.catalog.model.search.SearchCandidate;
import com.nuclea.catalog.model.search.SearchFilters;
import com.nuclea.catalog.model.system.ProductSystem;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public final class InMemoryCatalog {
    public final Map<String, Product> products = new LinkedHashMap<>();
    public final Map<String, ProductSystem> systems = new LinkedHashMap<>();
    public final Map<String, CatalogComponent> components = new LinkedHashMap<>();
    public final Map<String, Integration> integrations = new LinkedHashMap<>();
    public final List<DictionaryTerm> terms = new ArrayList<>();
    public final List<String> synonyms = new ArrayList<>();
    public final List<ProductSystem> systemUpdates = new ArrayList<>();
    public final List<Integration> integrationUpdates = new ArrayList<>();
    public final List<SearchFilters> candidateQueries = new ArrayList<>();
    public List<SearchCandidate> candidates = List.of();
    public RuntimeException existsFailure;
    private int lastId;

    public FindProductGateway productGateway() {
        return new FindProductGateway() {
            @Override
            public Optional<Product> findByName(String name) {
                return Optional.ofNullable(products.get(name));
            }

            @Override
            public List<Product> list(boolean includeInactive) {
                return List.copyOf(products.values());
            }
        };
    }

    public SystemGateway systemGateway() {
        return new SystemGateway();
    }

    public FindComponentsGateway componentGateway() {
        return new FindComponentsGateway() {
            @Override
            public Optional<CatalogComponent> findByName(String name) {
                return Optional.ofNullable(components.get(name));
            }

            @Override
            public List<CatalogComponent> findByNames(Collection<String> names) {
                return names.stream().distinct().map(components::get).filter(Objects::nonNull).toList();
            }

            @Override
            public List<CatalogComponent> list(ComponentType typeOrNull) {
                return List.copyOf(components.values());
            }
        };
    }

    public IntegrationGateway integrationGateway() {
        return new IntegrationGateway();
    }

    public DictionaryGateway dictionaryGateway() {
        return new DictionaryGateway();
    }

    public SearchCatalogGateway searchGateway() {
        return filters -> {
            candidateQueries.add(filters);
            return candidates;
        };
    }

    public final class SystemGateway implements FindSystemGateway, SaveSystemGateway {
        @Override
        public Optional<ProductSystem> findByProduct(String product) {
            return Optional.ofNullable(systems.get(product));
        }

        @Override
        public List<ProductSystem> findByComponent(String component) {
            return systems.values().stream().filter(system -> system.contains(component)).toList();
        }

        @Override
        public ProductSystem insert(ProductSystem system) {
            if (systems.putIfAbsent(system.product(), system) != null) {
                throw new SystemAlreadyExistsException(system.product());
            }
            return system;
        }

        @Override
        public void update(ProductSystem previous, ProductSystem updated) {
            systems.put(updated.product(), updated);
            systemUpdates.add(updated);
        }
    }

    public final class IntegrationGateway
            implements FindIntegrationsGateway, SaveIntegrationGateway, DeleteIntegrationGateway {
        @Override
        public Optional<Integration> findById(String id) {
            return Optional.ofNullable(integrations.get(id));
        }

        @Override
        public List<Integration> findByProduct(String product) {
            return integrations.values().stream().filter(item -> item.product().equals(product)).toList();
        }

        @Override
        public List<Integration> findByProductAndComponent(String product, String component) {
            return findByProduct(product).stream()
                .filter(item -> item.originId().equals(component) || item.destinationId().equals(component))
                .toList();
        }

        @Override
        public boolean exists(IntegrationKey key) {
            if (existsFailure != null) {
                throw existsFailure;
            }
            return integrations.values().stream().anyMatch(item -> item.key().equals(key));
        }

        @Override
        public Integration insert(Integration integration) {
            if (exists(integration.key())) {
                throw new DuplicateIntegrationException(integration.key());
            }
            Integration saved = integration.withId("id-" + ++lastId + "-new");
            integrations.put(saved.id(), saved);
            return saved;
        }

        @Override
        public void update(Integration previous, Integration updated) {
            integrations.put(updated.id(), updated);
            integrationUpdates.add(updated);
        }

        @Override
        public void delete(String id) {
            integrations.remove(id);
        }
    }

    public final class DictionaryGateway implements FindDictionaryTermGateway, SaveDictionaryTermGateway {
        @Override
        public Optional<DictionaryTerm> findByMatchKey(Set<DictionaryCategory> categories, String matchKey) {
            return terms.stream()
                .filter(term -> categories.contains(term.category()) && term.matchKeys().contains(matchKey))
                .findFirst();
        }

        @Override
        public List<DictionaryTerm> suggest(Set<DictionaryCategory> categories, MatchPrefix prefix, int limit) {
            return List.of();
        }

        @Override
        public Optional<DictionaryTerm> findById(String id) {
            return terms.stream().filter(term -> term.id().equals(id)).findFirst();
        }

        @Override
        public List<DictionaryTerm> list(DictionaryCategory category) {
            return terms.stream()
                .filter(term -> term.category() == category)
                .sorted(Comparator.comparing(DictionaryTerm::key))
                .toList();
        }

        @Override
        public DictionaryTerm insert(DictionaryTerm term) {
            return term;
        }

        @Override
        public void addSynonym(String termId, Synonym synonym) {
            synonyms.add(termId + "=" + synonym.value());
        }
    }
}
