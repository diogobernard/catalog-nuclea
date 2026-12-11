package com.db.invoice_service.load

import io.gatling.javaapi.core.CoreDsl.StringBody
import io.gatling.javaapi.core.CoreDsl.atOnceUsers
import io.gatling.javaapi.core.CoreDsl.exec
import io.gatling.javaapi.core.CoreDsl.global
import io.gatling.javaapi.core.CoreDsl.holdFor
import io.gatling.javaapi.core.CoreDsl.jsonPath
import io.gatling.javaapi.core.CoreDsl.reachRps
import io.gatling.javaapi.core.CoreDsl.scenario
import io.gatling.javaapi.core.Session
import io.gatling.javaapi.core.Simulation
import io.gatling.javaapi.http.HttpDsl.http
import io.gatling.javaapi.http.HttpDsl.status
import java.time.Duration
import java.util.UUID

private const val CONEXOES_PADRAO = "300"
private const val LATENCIA_MAXIMA_POST_MS = "3000"
private const val PERCENTUAL_ACEITO = 100.0
private const val RAMPA_VAZAO_S = 1L
private val PATAMAR_MAXIMO: Duration = Duration.ofMinutes(10)

// Modelo fechado: cada um dos N usuários virtuais (load.maxConexoes) mantém uma conexão keep-alive e envia
// POSTs em sequência, com a vazão total limitada a USUARIOS_POR_SEGUNDO. Serve a clientes cuja rede não
// abre centenas de conexões novas por segundo. Se a API ficar lenta, a vazão cai em vez de abrir conexões.
class PostIngressPooledLoadSimulation : Simulation() {
    private val httpRequests = requisicoesCarga()
    private val connections =
        System.getProperty("load.maxConexoes", CONEXOES_PADRAO).toInt().coerceIn(1, httpRequests.toInt())
    private val maxLatencyMs = System.getProperty("load.post.maxMs", LATENCIA_MAXIMA_POST_MS).toInt()

    private val post =
        exec { session -> session.set("chave", UUID.randomUUID().toString()) }
            .exec(
                http("POST solicitação")
                    .post("/issuance-requests")
                    .header("X-Client-Id", clienteCarga(httpRequests))
                    .header("Idempotency-Key", "#{chave}")
                    .body(StringBody(PEDIDO_CARGA))
                    .check(status().`is`(202), jsonPath("$.id").exists()),
            )

    private val ingress =
        scenario("Ingresso: POST com $connections conexões keep-alive")
            .repeat { session -> requestsFor(session) }
            .on(post)

    // Distribui o total entre os usuários: os primeiros recebem uma requisição a mais quando não divide exato.
    private fun requestsFor(session: Session): Int {
        val index = session.userId() - 1
        val base = httpRequests / connections
        val extra = if (index < httpRequests % connections) 1 else 0
        return (base + extra).toInt()
    }

    init {
        setUp(ingress.injectOpen(atOnceUsers(connections)))
            .throttle(reachRps(USUARIOS_POR_SEGUNDO.toInt()).during(RAMPA_VAZAO_S), holdFor(PATAMAR_MAXIMO))
            .protocols(protocoloCarga())
            .assertions(
                global().successfulRequests().percent().shouldBe(PERCENTUAL_ACEITO),
                global().responseTime().max().lte(maxLatencyMs),
            )
    }
}
