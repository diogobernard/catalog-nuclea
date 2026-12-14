package com.nuclea.catalog.support;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Query;
import org.testcontainers.mongodb.MongoDBContainer;

@Tag("integration")
@SpringBootTest
public abstract class MongoIntegrationTest {
    public static final String MONGO_IMAGE = "mongo:8.0.40";

    @ServiceConnection
    protected static final MongoDBContainer MONGO = new MongoDBContainer(MONGO_IMAGE);

    static {
        MONGO.start();
    }

    @Autowired
    protected MongoOperations mongo;

    @BeforeEach
    void cleanCollections() {
        mongo.getCollectionNames().stream()
            .filter(name -> !name.startsWith("system."))
            .forEach(name -> mongo.remove(new Query(), name));
    }
}
