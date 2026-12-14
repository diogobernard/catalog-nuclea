package com.nuclea.catalog.gateway.mongo;

import static org.springframework.data.mongodb.core.query.Criteria.where;

import com.mongodb.client.result.UpdateResult;
import com.nuclea.catalog.exception.TermKeyInUseException;
import com.nuclea.catalog.gateway.FindDictionaryTermGateway;
import com.nuclea.catalog.gateway.SaveDictionaryTermGateway;
import com.nuclea.catalog.model.dictionary.ComparisonForms;
import com.nuclea.catalog.model.dictionary.DictionaryCategory;
import com.nuclea.catalog.model.dictionary.DictionaryTerm;
import com.nuclea.catalog.model.dictionary.MatchPrefix;
import com.nuclea.catalog.model.dictionary.Synonym;
import com.nuclea.catalog.model.dictionary.TermNormalizer;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

@Component
public final class MongoDictionaryGateway implements FindDictionaryTermGateway, SaveDictionaryTermGateway {
    private static final Logger LOGGER = LoggerFactory.getLogger(MongoDictionaryGateway.class);
    private static final String RESOURCE = "dictionary";
    private static final String CATEGORY_FIELD = "category";
    private static final String MATCH_KEYS_FIELD = "match_keys";
    private static final String KEY_FIELD = "key";
    private static final String SYNONYM_REGISTERED =
        "evento=sinonimo_registrado recurso=dictionary termo={} variacao=\"{}\"";
    private static final String SYNONYM_CONFLICT =
        "evento=sinonimo_conflitante recurso=dictionary termo={} variacao=\"{}\"";
    private static final Pattern NON_LITERAL = Pattern.compile("[^\\p{L}\\p{N}]");

    private final MongoOperations mongo;
    private final MongoGuard guard;

    public MongoDictionaryGateway(MongoOperations mongo, MongoGuard guard) {
        this.mongo = mongo;
        this.guard = guard;
    }

    @Override
    public Optional<DictionaryTerm> findByMatchKey(Set<DictionaryCategory> categories, String matchKey) {
        Query query = Query.query(inCategories(categories).and(MATCH_KEYS_FIELD).is(matchKey));
        MongoOperationContext context = begin("consultar", "forma=" + matchKey);
        return Optional.ofNullable(findOne(context, query)).map(DictionaryTermDocument::toDomain);
    }

    @Override
    public List<DictionaryTerm> suggest(Set<DictionaryCategory> categories, MatchPrefix prefix, int limit) {
        String startsWith = "^" + NON_LITERAL.matcher(prefix.value()).replaceAll("\\\\$0");
        Query query = Query.query(inCategories(categories).and(MATCH_KEYS_FIELD).regex(startsWith))
            .with(Sort.by(KEY_FIELD))
            .limit(limit);
        return find(begin("buscar", "prefixo=" + prefix.value()), query);
    }

    @Override
    public Optional<DictionaryTerm> findById(String id) {
        DictionaryTermDocument found =
            guard.call(begin("consultar", "termo=" + id), () -> mongo.findById(id, DictionaryTermDocument.class));
        return Optional.ofNullable(found).map(DictionaryTermDocument::toDomain);
    }

    @Override
    public List<DictionaryTerm> list(DictionaryCategory category) {
        Query query = Query.query(where(CATEGORY_FIELD).is(category.value())).with(Sort.by(KEY_FIELD));
        return find(begin("listar", "categoria=" + category.value()), query);
    }

    @Override
    public DictionaryTerm insert(DictionaryTerm term) {
        try {
            MongoOperationContext context = begin("criar", "termo=" + term.id());
            DictionaryTermDocument saved = guard.call(context, () -> mongo.insert(DictionaryTermDocument.fromDomain(term)));
            LOGGER.info("evento=termo_criado recurso=dictionary termo={}", saved.id());
            return saved.toDomain();
        } catch (DuplicateKeyException duplicate) {
            throw new TermKeyInUseException(term.key(), conflictingId(term));
        }
    }

    @Override
    public void addSynonym(String termId, Synonym synonym) {
        ComparisonForms forms = TermNormalizer.comparisonForms(synonym.value());
        Update update = new Update()
            .addToSet("synonyms", synonym.value())
            .addToSet(MATCH_KEYS_FIELD).each(forms.compact(), forms.withoutSuffix());
        Query byId = Query.query(where("_id").is(termId));
        try {
            MongoOperationContext context = begin("editar", "termo=" + termId);
            UpdateResult result = guard.call(context, () -> mongo.updateFirst(byId, update, DictionaryTermDocument.class));
            if (result.getModifiedCount() > 0) {
                LOGGER.info(SYNONYM_REGISTERED, termId, LogSanitizer.sanitize(synonym.value()));
            }
        } catch (DuplicateKeyException conflict) {
            LOGGER.warn(SYNONYM_CONFLICT, termId, LogSanitizer.sanitize(synonym.value()));
        }
    }

    private String conflictingId(DictionaryTerm term) {
        Query query = Query.query(inCategories(term.category().keySpace()).and(MATCH_KEYS_FIELD).in(term.matchKeys()));
        return Optional.ofNullable(findOne(begin("consultar", "termo=" + term.id()), query))
            .map(DictionaryTermDocument::id)
            .orElse(term.id());
    }

    private DictionaryTermDocument findOne(MongoOperationContext context, Query query) {
        return guard.call(context, () -> mongo.findOne(query, DictionaryTermDocument.class));
    }

    private List<DictionaryTerm> find(MongoOperationContext context, Query query) {
        return guard.call(context, () -> mongo.find(query, DictionaryTermDocument.class)).stream()
            .map(DictionaryTermDocument::toDomain)
            .toList();
    }

    private static Criteria inCategories(Set<DictionaryCategory> categories) {
        return where(CATEGORY_FIELD).in(categories.stream().map(DictionaryCategory::value).toList());
    }

    private static MongoOperationContext begin(String operation, String identifiers) {
        return MongoOperationContext.begin(RESOURCE, operation, identifiers);
    }
}
