package com.nuclea.catalog.gateway.mongo;

import java.util.function.Supplier;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Component;

/**
 * Executa uma operação do MongoDB aplicando o tratamento comum de falhas. A chave duplicada passa intacta,
 * porque cada gateway a traduz para a recusa de domínio correspondente.
 */
@Component
public class MongoGuard {
    private final MongoFailureHandler failures;

    public MongoGuard(MongoFailureHandler failures) {
        this.failures = failures;
    }

    public <T> T call(MongoOperationContext context, Supplier<T> operation) {
        try {
            return operation.get();
        } catch (DuplicateKeyException duplicate) {
            throw duplicate;
        } catch (DataAccessException failure) {
            throw failures.translate(context, failure);
        }
    }

    public void run(MongoOperationContext context, Runnable operation) {
        call(context, () -> {
            operation.run();
            return null;
        });
    }
}
