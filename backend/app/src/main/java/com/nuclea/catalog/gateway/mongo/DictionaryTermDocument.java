package com.nuclea.catalog.gateway.mongo;

import com.nuclea.catalog.model.dictionary.DictionaryCategory;
import com.nuclea.catalog.model.dictionary.DictionaryTerm;
import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

@Document("dictionary")
record DictionaryTermDocument(
        @Id String id,
        String category,
        String key,
        String label,
        List<String> synonyms,
        Boolean active,
        @Field("match_keys") List<String> matchKeys) {

    static DictionaryTermDocument fromDomain(DictionaryTerm term) {
        return new DictionaryTermDocument(
            term.id(),
            term.category().value(),
            term.key(),
            term.label(),
            term.synonyms().isEmpty() ? null : term.synonyms(),
            term.active(),
            term.matchKeys().stream().sorted().toList());
    }

    DictionaryTerm toDomain() {
        DictionaryCategory termCategory = DictionaryCategory.fromValue(category);
        return new DictionaryTerm(termCategory, key, label, synonyms, active == null || active);
    }
}
