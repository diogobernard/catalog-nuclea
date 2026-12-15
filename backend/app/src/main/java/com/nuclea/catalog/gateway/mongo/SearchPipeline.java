package com.nuclea.catalog.gateway.mongo;

import com.nuclea.catalog.model.search.SearchFilters;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;

final class SearchPipeline {
    private static final String MATCH = "$match";
    private static final String OR = "$or";
    private static final String ELEM_MATCH = "$elemMatch";
    private static final String LANGUAGE_NAME = "info.language.name";
    private static final String LANGUAGE_VERSION = "info.language.version";
    private static final String STACK = "info.stack";
    private static final String TECHNOLOGY = "info.technology";
    private static final String TECHNOLOGY_VERSION = "info.version";

    private SearchPipeline() {
    }

    static List<Document> stages(SearchFilters filters) {
        List<Document> stages = new ArrayList<>();
        stages.add(new Document(MATCH, componentMatch(filters)));
        stages.add(systemsLookup());
        stages.add(new Document("$unwind", new Document("path", "$systems").append("preserveNullAndEmptyArrays", true)));
        if (filters.product() != null) {
            stages.add(new Document(MATCH, new Document("systems.product", filters.product())));
        }
        stages.add(productLookup());
        stages.add(chosenItem());
        if (filters.hasVersion()) {
            stages.add(new Document(MATCH, new Document(OR, versionInProductOrComponent(filters))));
        }
        stages.add(projection());
        if (filters.page() != null) {
            paginate(stages, filters);
        }
        return stages;
    }

    private static void paginate(List<Document> stages, SearchFilters filters) {
        if (!filters.includeInactive()) {
            stages.add(new Document(MATCH, new Document("active", new Document("$ne", false))));
        }
        Document missing = new Document("$eq", List.of(new Document("$type", "$product"), "missing"));
        stages.add(new Document("$set", new Document("unassigned", missing)));
        stages.add(new Document("$sort", new Document("unassigned", 1).append("product", 1).append("_id", 1)));
        stages.add(new Document("$skip", (filters.page() - 1L) * SearchFilters.PAGE_SIZE));
        stages.add(new Document("$limit", SearchFilters.PAGE_SIZE + 1));
    }

    private static Document componentMatch(SearchFilters filters) {
        Document match = new Document();
        if (filters.component() != null) {
            match.append("_id", filters.component());
        }
        if (filters.hasTechnology()) {
            match.append(OR, technologyConditions(filters));
        }
        return match;
    }

    private static List<Document> technologyConditions(SearchFilters filters) {
        String name = filters.technology();
        if (!filters.hasVersion()) {
            return List.of(
                new Document(LANGUAGE_NAME, name), new Document(STACK + ".name", name), new Document(TECHNOLOGY, name));
        }
        String version = filters.version();
        Document variableOrFixed = new Document("name", name)
            .append(OR, List.of(new Document("version", version), new Document("available_versions", version)));
        return List.of(languageCondition(name, version), new Document(STACK, new Document(ELEM_MATCH, variableOrFixed)),
            technologyCondition(name, version));
    }

    private static List<Document> versionInProductOrComponent(SearchFilters filters) {
        String name = filters.technology();
        String version = filters.version();
        Document chosen = new Document("name", name).append("version", version);
        return List.of(
            new Document("item.stack", new Document(ELEM_MATCH, chosen))
                .append(STACK, new Document(ELEM_MATCH, new Document("name", name).append("available_versions", version))),
            new Document(STACK, new Document(ELEM_MATCH, chosen)),
            languageCondition(name, version),
            technologyCondition(name, version));
    }

    private static Document languageCondition(String name, String version) {
        return new Document(LANGUAGE_NAME, name).append(LANGUAGE_VERSION, version);
    }

    private static Document technologyCondition(String name, String version) {
        return new Document(TECHNOLOGY, name).append(TECHNOLOGY_VERSION, version);
    }

    private static Document systemsLookup() {
        return new Document("$lookup", new Document("from", "systems")
            .append("localField", "_id")
            .append("foreignField", "components.component")
            .append("as", "systems"));
    }

    private static Document productLookup() {
        return new Document("$lookup", new Document("from", "products")
            .append("localField", "systems.product")
            .append("foreignField", "_id")
            .append("as", "owner"));
    }

    private static Document chosenItem() {
        Document filter = new Document("input", new Document("$ifNull", List.of("$systems.components", List.of())))
            .append("as", "candidate")
            .append("cond", new Document("$eq", List.of("$$candidate.component", "$_id")));
        return new Document("$addFields", new Document("item", new Document("$first", new Document("$filter", filter))));
    }

    private static Document projection() {
        return new Document("$project", new Document("type", 1)
            .append("description", 1)
            .append("info", 1)
            .append("item", 1)
            .append("product", "$systems.product")
            .append("active", new Document("$first", "$owner.active")));
    }
}
