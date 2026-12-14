package com.nuclea.catalog.gateway.mongo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.nuclea.catalog.exception.TermKeyInUseException;
import com.nuclea.catalog.model.dictionary.DictionaryCategory;
import com.nuclea.catalog.model.dictionary.DictionaryTerm;
import com.nuclea.catalog.model.dictionary.MatchPrefix;
import com.nuclea.catalog.model.dictionary.Synonym;
import com.nuclea.catalog.support.LogCapture;
import com.nuclea.catalog.support.MongoIntegrationTest;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class MongoDictionaryGatewayIT extends MongoIntegrationTest {
    private static final Set<DictionaryCategory> TECHNOLOGY = Set.of(DictionaryCategory.TECHNOLOGY);

    private final DictionaryTerm postgres = term(DictionaryCategory.TECHNOLOGY, "postgres", "PostgreSQL");

    @Autowired
    private MongoDictionaryGateway gateway;

    @Test
    void busca_exata_por_forma_de_comparacao_na_categoria() {
        gateway.insert(postgres);

        assertEquals(Optional.of(postgres), gateway.findByMatchKey(TECHNOLOGY, "postgresql"));
        assertEquals(Optional.empty(), gateway.findByMatchKey(TECHNOLOGY, "postgis"));
        assertEquals(Optional.empty(), gateway.findByMatchKey(Set.of(DictionaryCategory.LANGUAGE), "postgres"));
    }

    @Test
    void sugere_pelo_prefixo_ordenado_pela_chave_e_com_limite() {
        gateway.insert(term(DictionaryCategory.TECHNOLOGY, "postgres", "PostgreSQL"));
        gateway.insert(term(DictionaryCategory.TECHNOLOGY, "postgis", "PostGIS"));
        gateway.insert(term(DictionaryCategory.TECHNOLOGY, "kafka", "Kafka"));

        var all = gateway.suggest(TECHNOLOGY, MatchPrefix.of("post"), 10);
        var limited = gateway.suggest(TECHNOLOGY, MatchPrefix.of("post"), 1);

        assertEquals(List.of("postgis", "postgres"), all.stream().map(DictionaryTerm::key).toList());
        assertEquals(List.of("postgis"), limited.stream().map(DictionaryTerm::key).toList());
    }

    @Test
    void escapa_o_prefixo_para_nao_interpretar_caracteres_de_regex() {
        gateway.insert(term(DictionaryCategory.TECHNOLOGY, "cpp", "C++"));
        gateway.insert(term(DictionaryCategory.TECHNOLOGY, "csharp", "CSharp"));

        var suggestions = gateway.suggest(TECHNOLOGY, MatchPrefix.of("c++"), 10);

        assertEquals(List.of("cpp"), suggestions.stream().map(DictionaryTerm::key).toList());
    }

    @Test
    void add_synonym_e_idempotente_e_atualiza_as_formas_de_comparacao() {
        gateway.insert(postgres);

        gateway.addSynonym("technology:postgres", new Synonym("postgresDB"));
        gateway.addSynonym("technology:postgres", new Synonym("postgresDB"));

        var stored = mongo.findById("technology:postgres", Document.class, "dictionary");
        assertEquals(List.of("postgresDB"), stored.getList("synonyms", String.class));
        assertEquals(Set.of("postgres", "postgresql", "postgresdb"), Set.copyOf(stored.getList("match_keys", String.class)));
        assertEquals("postgres", gateway.findByMatchKey(TECHNOLOGY, "postgresdb").orElseThrow().key());
    }

    @Test
    void registra_log_de_termo_criado_e_de_sinonimo_uma_unica_vez() {
        try (LogCapture logs = LogCapture.of(MongoDictionaryGateway.class)) {
            gateway.insert(postgres);
            gateway.addSynonym("technology:postgres", new Synonym("POSTGRES"));
            gateway.addSynonym("technology:postgres", new Synonym("POSTGRES"));

            assertEquals(
                List.of(
                    "evento=termo_criado recurso=dictionary termo=technology:postgres",
                    "evento=sinonimo_registrado recurso=dictionary termo=technology:postgres variacao=\"POSTGRES\""),
                logs.messages());
        }
    }

    @Test
    void indice_unico_recusa_termo_com_forma_de_comparacao_repetida_na_categoria() {
        gateway.insert(postgres);
        var variation = term(DictionaryCategory.TECHNOLOGY, "pg", "Postgres");

        var erro = assertThrows(TermKeyInUseException.class, () -> gateway.insert(variation));

        assertEquals("technology:postgres", erro.existingId());
    }

    @Test
    void mesma_chave_em_categorias_sem_espaco_compartilhado_e_aceita() {
        gateway.insert(term(DictionaryCategory.LANGUAGE, "kotlin", "Kotlin"));

        gateway.insert(term(DictionaryCategory.PROTOCOL, "kotlin", "Kotlin"));

        assertEquals(1, gateway.list(DictionaryCategory.PROTOCOL).size());
    }

    @Test
    void sinonimo_que_conflita_com_outro_termo_e_registrado_como_aviso_sem_falhar() {
        gateway.insert(term(DictionaryCategory.TECHNOLOGY, "xdbdb", "Xdbdb"));
        gateway.insert(term(DictionaryCategory.TECHNOLOGY, "x", "X"));

        try (LogCapture logs = LogCapture.of(MongoDictionaryGateway.class)) {
            gateway.addSynonym("technology:xdbdb", new Synonym("XDB"));

            assertTrue(logs.messages().getFirst().startsWith("evento=sinonimo_conflitante"));
        }
    }

    @Test
    void consulta_por_identificador_e_lista_a_categoria_ordenada_pela_chave() {
        gateway.insert(term(DictionaryCategory.TECHNOLOGY, "redis", "Redis"));
        gateway.insert(postgres);

        assertEquals(Optional.of(postgres), gateway.findById("technology:postgres"));
        assertEquals(Optional.empty(), gateway.findById("technology:x"));
        assertEquals(List.of("postgres", "redis"), gateway.list(DictionaryCategory.TECHNOLOGY).stream().map(DictionaryTerm::key).toList());
    }

    private static DictionaryTerm term(DictionaryCategory category, String key, String label) {
        return DictionaryTerm.newTerm(category, key, label);
    }
}
