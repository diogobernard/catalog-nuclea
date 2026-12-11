package com.db.invoice_service.load;

import static com.db.invoice_service.load.CargaComum.PEDIDO_CARGA;
import static com.db.invoice_service.load.CargaComum.USUARIOS_POR_SEGUNDO;
import static com.db.invoice_service.load.CargaComum.clienteCarga;
import static com.db.invoice_service.load.CargaComum.protocoloCarga;
import static com.db.invoice_service.load.CargaComum.requisicoesCarga;
import static io.gatling.javaapi.core.CoreDsl.StringBody;
import static io.gatling.javaapi.core.CoreDsl.atOnceUsers;
import static io.gatling.javaapi.core.CoreDsl.exec;
import static io.gatling.javaapi.core.CoreDsl.global;
import static io.gatling.javaapi.core.CoreDsl.holdFor;
import static io.gatling.javaapi.core.CoreDsl.jsonPath;
import static io.gatling.javaapi.core.CoreDsl.reachRps;
import static io.gatling.javaapi.core.CoreDsl.scenario;
import static io.gatling.javaapi.http.HttpDsl.http;
import static io.gatling.javaapi.http.HttpDsl.status;

import io.gatling.javaapi.core.ChainBuilder;
import io.gatling.javaapi.core.ScenarioBuilder;
import io.gatling.javaapi.core.Session;
import io.gatling.javaapi.core.Simulation;
import java.time.Duration;
import java.util.UUID;

// Modelo fechado: cada um dos N usuários virtuais (load.maxConexoes) mantém uma conexão keep-alive e envia
// POSTs em sequência, com a vazão total limitada a USUARIOS_POR_SEGUNDO. Serve a clientes cuja rede não
// abre centenas de conexões novas por segundo. Se a API ficar lenta, a vazão cai em vez de abrir conexões.
public final class PostIngressPooledLoadSimulation extends Simulation {
    private static final String CONEXOES_PADRAO = "300";
    private static final String LATENCIA_MAXIMA_POST_MS = "3000";
    private static final double PERCENTUAL_ACEITO = 100.0;
    private static final long RAMPA_VAZAO_S = 1L;
    private static final Duration PATAMAR_MAXIMO = Duration.ofMinutes(10);

    private final long httpRequests = requisicoesCarga();
    private final int connections = Math.clamp(
        Integer.parseInt(System.getProperty("load.maxConexoes", CONEXOES_PADRAO)),
        1,
        Math.toIntExact(httpRequests));
    private final int maxLatencyMs =
        Integer.parseInt(System.getProperty("load.post.maxMs", LATENCIA_MAXIMA_POST_MS));

    private final ChainBuilder post = exec(session -> session.set("chave", UUID.randomUUID().toString()))
        .exec(http("POST solicitação")
            .post("/issuance-requests")
            .header("X-Client-Id", clienteCarga(httpRequests))
            .header("Idempotency-Key", "#{chave}")
            .body(StringBody(PEDIDO_CARGA))
            .check(status().is(202), jsonPath("$.id").exists()));

    private final ScenarioBuilder ingress =
        scenario("Ingresso: POST com " + connections + " conexões keep-alive")
            .repeat(this::requestsFor)
            .on(post);

    {
        setUp(ingress.injectOpen(atOnceUsers(connections)))
            .throttle(reachRps(USUARIOS_POR_SEGUNDO).during(RAMPA_VAZAO_S), holdFor(PATAMAR_MAXIMO))
            .protocols(protocoloCarga())
            .assertions(
                global().successfulRequests().percent().shouldBe(PERCENTUAL_ACEITO),
                global().responseTime().max().lte(maxLatencyMs));
    }

    // Distribui o total entre os usuários: os primeiros recebem uma requisição a mais quando não divide exato.
    private int requestsFor(Session session) {
        long index = session.userId() - 1;
        long base = httpRequests / connections;
        long extra = index < httpRequests % connections ? 1 : 0;
        return Math.toIntExact(base + extra);
    }
}
