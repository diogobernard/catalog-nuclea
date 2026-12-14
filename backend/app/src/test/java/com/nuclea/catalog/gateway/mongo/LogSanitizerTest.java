package com.nuclea.catalog.gateway.mongo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class LogSanitizerTest {
    @ParameterizedTest
    @ValueSource(strings = {
        "mongodb://usuario:<DB_PASSWORD_FICTICIA>@db.interno:27017/catalog?authSource=admin",
        "mongodb+srv://usuario:<DB_PASSWORD_FICTICIA>@cluster.interno/catalog",
        "MONGODB://usuario:<DB_PASSWORD_FICTICIA>@db.interno/catalog",
    })
    void remove_a_uri_de_conexao_por_inteiro(String uri) {
        String message = "Falha ao conectar em " + uri + " e a conexao foi encerrada";

        String sanitized = LogSanitizer.sanitize(message);

        assertEquals("Falha ao conectar em [REMOVIDO] e a conexao foi encerrada", sanitized);
    }

    @Test
    void neutraliza_quebras_de_linha_e_caracteres_de_controle() {
        String sanitized = LogSanitizer.sanitize("componente\r\nevento=falso\tfim\u0000");

        assertEquals("componente  evento=falso fim ", sanitized);
    }

    @Test
    void mantem_o_texto_sem_dados_sensiveis() {
        assertEquals("Timed out after 5000 ms", LogSanitizer.sanitize("Timed out after 5000 ms"));
    }

    @Test
    void trata_texto_ausente_como_vazio() {
        assertEquals("", LogSanitizer.sanitize(null));
    }
}
