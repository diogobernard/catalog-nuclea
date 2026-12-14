package com.nuclea.catalog;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.nuclea.catalog.support.MongoIntegrationTest;
import org.junit.jupiter.api.Test;

class ApplicationIT extends MongoIntegrationTest {
    @Test
    void sobe_a_aplicacao_pelo_metodo_main() {
        Application.main(new String[] {
            "--spring.main.web-application-type=none",
            "--spring.mongodb.uri=" + MONGO.getReplicaSetUrl("catalog"),
        });

        assertEquals(1, mongo.indexOps("systems").getIndexInfo().stream().filter(i -> i.isUnique()).count());
    }
}
