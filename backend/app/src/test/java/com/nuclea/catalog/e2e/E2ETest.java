package com.nuclea.catalog.e2e;

import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Query;
import org.testcontainers.mongodb.MongoDBContainer;

@Tag("e2e")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
public abstract class E2ETest {
    private static final String MONGO_IMAGE = "mongo:8.0.40";
    private static final AtomicInteger SEQUENCE = new AtomicInteger();

    @ServiceConnection
    private static final MongoDBContainer MONGO = new MongoDBContainer(MONGO_IMAGE);

    static {
        MONGO.start();
    }

    @LocalServerPort
    private int port;

    @Autowired
    private MongoOperations mongo;

    protected ApiClient api;
    protected CatalogFixtures catalog;
    protected MongoAssertions stored;

    @BeforeEach
    void prepareEnvironment() {
        mongo.getCollectionNames().stream()
            .filter(name -> !name.startsWith("system."))
            .forEach(name -> mongo.remove(new Query(), name));
        api = new ApiClient("http://localhost:" + port);
        catalog = new CatalogFixtures(api);
        stored = new MongoAssertions(mongo);
        catalog.registerTerms();
    }

    protected static String unique(String base) {
        return base + "-" + SEQUENCE.incrementAndGet();
    }
}
