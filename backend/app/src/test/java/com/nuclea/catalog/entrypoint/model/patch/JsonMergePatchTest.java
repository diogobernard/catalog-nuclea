package com.nuclea.catalog.entrypoint.model.patch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class JsonMergePatchTest {
    private final JsonMapper mapper = JsonMapper.builder().build();

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', textBlock = """
        valor substitui                    | {"a":"b"}                | {"a":"c"}             | {"a":"c"}
        campo novo e adicionado            | {"a":"b"}                | {"b":"c"}             | {"a":"b","b":"c"}
        null remove o campo                | {"a":"b"}                | {"a":null}            | {}
        null remove so o campo informado   | {"a":"b","b":"c"}        | {"a":null}            | {"b":"c"}
        lista substitui a lista            | {"a":["b"]}              | {"a":"c"}             | {"a":"c"}
        valor substitui a lista            | {"a":"c"}                | {"a":["b"]}           | {"a":["b"]}
        objeto mescla campo a campo        | {"a":{"b":"c"}}          | {"a":{"b":"d","c":null}} | {"a":{"b":"d"}}
        objeto substitui valor simples     | {"a":"b"}                | {"a":{"c":"d"}}       | {"a":{"c":"d"}}
        objeto ausente e criado sem nulls  | {}                       | {"a":{"b":{"c":null}}}| {"a":{"b":{}}}
        patch vazio preserva               | {"a":"b"}                | {}                    | {"a":"b"}
        patch nao objeto substitui tudo    | {"a":"foo"}              | ["c"]                 | ["c"]
        patch texto substitui tudo         | {"a":"foo"}              | "bar"                 | "bar"
        patch null substitui tudo          | {"a":"foo"}              | null                  | null
        patch objeto sobre alvo nao objeto | ["a","b"]                | {"a":"b"}             | {"a":"b"}
        elementos da lista sao substituidos| {"a":[{"b":"c"}]}        | {"a":[1]}             | {"a":[1]}
        nulos aninhados na lista ficam     | {}                       | {"a":[{"b":"c"}]}     | {"a":[{"b":"c"}]}
        """)
    void aplica_os_casos_da_rfc_7396(String caso, String target, String patch, String expected) {
        JsonNode result = JsonMergePatch.apply(mapper.readTree(target), mapper.readTree(patch));

        assertEquals(mapper.readTree(expected), result);
    }

    @Test
    void remove_o_campo_quando_a_lista_enviada_e_vazia() {
        JsonNode result = apply("{\"stack\":[{\"name\":\"jboss\"}],\"x\":1}", "{\"stack\":[]}");

        assertEquals(mapper.readTree("{\"x\":1}"), result);
    }

    @Test
    void remove_o_campo_quando_o_texto_enviado_e_vazio() {
        JsonNode result = apply("{\"description\":\"antiga\",\"x\":1}", "{\"description\":\"\"}");

        assertEquals(mapper.readTree("{\"x\":1}"), result);
    }

    @Test
    void remove_o_campo_vazio_em_objeto_aninhado() {
        JsonNode result = apply("{\"info\":{\"stack\":[1],\"kind\":\"queue\"}}", "{\"info\":{\"stack\":[]}}");

        assertEquals(mapper.readTree("{\"info\":{\"kind\":\"queue\"}}"), result);
    }

    @Test
    void preserva_zero_e_false_que_sao_valores() {
        JsonNode result = apply("{\"a\":1,\"b\":true}", "{\"a\":0,\"b\":false}");

        assertEquals(mapper.readTree("{\"a\":0,\"b\":false}"), result);
    }

    @Test
    void nao_altera_o_alvo_recebido() {
        JsonNode target = mapper.readTree("{\"a\":{\"b\":\"c\"}}");

        JsonNode result = JsonMergePatch.apply(target, mapper.readTree("{\"a\":{\"b\":\"d\"}}"));

        assertEquals(mapper.readTree("{\"a\":{\"b\":\"c\"}}"), target);
        assertNotSame(target, result);
    }

    private JsonNode apply(String target, String patch) {
        return JsonMergePatch.apply(mapper.readTree(target), mapper.readTree(patch));
    }
}
