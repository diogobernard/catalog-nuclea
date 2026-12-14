package com.nuclea.catalog.model.search;

import com.nuclea.catalog.model.graph.TechnologyVersion;
import com.nuclea.catalog.model.graph.TechnologyVersions;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class SearchResultAssembler {
    private static final Comparator<SearchResultItem> ORDER = Comparator
        .comparing(SearchResultItem::product, Comparator.nullsLast(Comparator.naturalOrder()))
        .thenComparing(SearchResultItem::component);

    private SearchResultAssembler() {
    }

    public static SearchResult assemble(SearchFilters filters, List<SearchCandidate> candidates) {
        List<SearchResultItem> items = candidates.stream()
            .filter(candidate -> isVisible(filters, candidate))
            .flatMap(candidate -> toItem(filters, candidate).stream())
            .sorted(ORDER)
            .toList();
        return new SearchResult(items);
    }

    private static boolean isVisible(SearchFilters filters, SearchCandidate candidate) {
        boolean productMatches = filters.product() == null || filters.product().equals(candidate.product());
        boolean componentMatches = filters.component() == null || filters.component().equals(candidate.component().name());
        boolean activeMatches = filters.includeInactive() || candidate.productActive();
        return productMatches && componentMatches && activeMatches;
    }

    private static Optional<SearchResultItem> toItem(SearchFilters filters, SearchCandidate candidate) {
        List<TechnologyVersion> all = TechnologyVersions.of(candidate.component(), candidate.systemItem());
        List<TechnologyVersion> matching = all.stream().filter(technology -> matches(filters, technology)).toList();
        if (filters.hasTechnology() && matching.isEmpty()) {
            return Optional.empty();
        }
        var item = new SearchResultItem(candidate.product(), candidate.component().name(), candidate.component().type(), matching);
        return Optional.of(item);
    }

    private static boolean matches(SearchFilters filters, TechnologyVersion technology) {
        if (!filters.hasTechnology()) {
            return true;
        }
        boolean sameName = technology.name().equals(filters.technology());
        boolean sameVersion = !filters.hasVersion() || Objects.equals(filters.version(), technology.version());
        return sameName && sameVersion;
    }
}
