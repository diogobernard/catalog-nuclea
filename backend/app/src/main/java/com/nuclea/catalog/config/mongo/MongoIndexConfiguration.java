package com.nuclea.catalog.config.mongo;

import com.nuclea.catalog.gateway.mongo.LogSanitizer;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.index.Index;

@Configuration(proxyBeanMethods = false)
public class MongoIndexConfiguration {
    static final String COMPONENTS = "components";
    static final String SYSTEMS = "systems";
    static final String INTEGRATIONS = "integrations";
    static final String DICTIONARY = "dictionary";
    private static final String STACK_NAME = "components.stack.name";
    private static final String STACK_VERSION = "components.stack.version";

    private static final Logger LOGGER = LoggerFactory.getLogger(MongoIndexConfiguration.class);

    @Bean
    SmartInitializingSingleton catalogIndexes(MongoOperations mongo) {
        return () -> createIndexes(mongo);
    }

    private static void createIndexes(MongoOperations mongo) {
        try {
            List<String> created = new ArrayList<>();
            created.addAll(ensure(mongo, COMPONENTS, index("type"), index("info.language.name")));
            created.addAll(ensure(mongo, COMPONENTS, index("info.stack.name"), index("info.technology")));
            created.addAll(ensure(mongo, SYSTEMS, unique("product"), index(STACK_NAME, STACK_VERSION)));
            created.addAll(ensure(mongo, SYSTEMS, index("components.component")));
            created.addAll(ensure(mongo, INTEGRATIONS, unique("product", "origin_id", "destination_id")));
            created.addAll(ensure(mongo, INTEGRATIONS, index("origin_id"), index("destination_id")));
            created.addAll(ensure(mongo, DICTIONARY, unique("category", "match_keys")));
            LOGGER.info("evento=indices_confirmados indices={}", created);
        } catch (RuntimeException failure) {
            LOGGER.error("evento=falha_indices mensagemOriginal=\"{}\"", LogSanitizer.sanitize(failure.getMessage()));
            throw new IllegalStateException("Falha ao criar os índices do catálogo", failure);
        }
    }

    private static List<String> ensure(MongoOperations mongo, String collection, Index... indexes) {
        List<String> names = new ArrayList<>();
        for (Index index : indexes) {
            names.add(collection + "." + mongo.indexOps(collection).createIndex(index));
        }
        return names;
    }

    private static Index index(String... fields) {
        Index index = new Index();
        for (String field : fields) {
            index.on(field, Direction.ASC);
        }
        return index;
    }

    private static Index unique(String... fields) {
        return index(fields).unique();
    }
}
