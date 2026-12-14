package com.nuclea.catalog.gateway.mongo;

import com.mongodb.MongoSocketReadTimeoutException;
import com.mongodb.MongoTimeoutException;
import java.net.SocketTimeoutException;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.QueryTimeoutException;
import org.springframework.stereotype.Component;

/**
 * Tratamento comum das falhas do driver nos gateways. Uma chave duplicada não é falha: cada gateway a
 * captura antes e a traduz para a exceção do domínio.
 */
@Component
public class MongoFailureHandler {
    static final String DATABASE_FAILURE_MESSAGE = "O banco do catálogo não respondeu";

    private static final Logger LOGGER = LoggerFactory.getLogger(MongoFailureHandler.class);
    private static final String TIMEOUT = "timeout";
    private static final List<Class<? extends Throwable>> TIMEOUT_TYPES = List.of(
        MongoTimeoutException.class,
        MongoSocketReadTimeoutException.class,
        QueryTimeoutException.class,
        SocketTimeoutException.class);

    public DatabaseFailureException translate(MongoOperationContext context, RuntimeException cause) {
        long durationMs = Duration.ofNanos(System.nanoTime() - context.startedAtNanos()).toMillis();
        LOGGER.error(
            "evento=falha_banco recurso={} operacao={} identificadores=\"{}\" tipoErro={} duracaoMs={} mensagemOriginal=\"{}\"",
            context.resource(),
            context.operation(),
            LogSanitizer.sanitize(context.identifiers()),
            errorType(cause),
            durationMs,
            LogSanitizer.sanitize(cause.getMessage()));
        return new DatabaseFailureException(DATABASE_FAILURE_MESSAGE, cause);
    }

    private static String errorType(Throwable cause) {
        boolean timeout = causeChain(cause).anyMatch(MongoFailureHandler::isTimeout);
        return timeout ? TIMEOUT : cause.getClass().getSimpleName();
    }

    private static Stream<Throwable> causeChain(Throwable cause) {
        return Stream.iterate(cause, Objects::nonNull, Throwable::getCause);
    }

    private static boolean isTimeout(Throwable throwable) {
        return TIMEOUT_TYPES.stream().anyMatch(type -> type.isInstance(throwable));
    }
}
