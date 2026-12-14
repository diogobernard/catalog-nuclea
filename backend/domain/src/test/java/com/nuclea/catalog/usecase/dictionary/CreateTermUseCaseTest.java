package com.nuclea.catalog.usecase.dictionary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.nuclea.catalog.exception.TermKeyInUseException;
import com.nuclea.catalog.model.dictionary.DictionaryCategory;
import com.nuclea.catalog.model.dictionary.DictionaryTerm;
import com.nuclea.catalog.support.FakeDictionary;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class CreateTermUseCaseTest {
    private final DictionaryTerm kafka = DictionaryTerm.newTerm(DictionaryCategory.TECHNOLOGY, "kafka", "Kafka");
    private final List<String> events = new ArrayList<>();
    private final FakeDictionary dictionary = new FakeDictionary(events, kafka);
    private final CreateTermUseCase useCase = new CreateTermUseCase(dictionary, dictionary);

    @Test
    void cria_termo_novo_com_a_chave_derivada_do_rotulo() {
        var creation = useCase.execute(new NewTerm(DictionaryCategory.FRAMEWORK, null, "Spring Boot"));

        assertEquals(TermOutcome.CREATED, creation.outcome());
        assertEquals("framework:spring-boot", creation.term().id());
        assertEquals(List.of("termo:framework:spring-boot"), events);
    }

    @Test
    void devolve_o_existente_quando_o_rotulo_ja_e_conhecido() {
        var creation = useCase.execute(new NewTerm(DictionaryCategory.TECHNOLOGY, null, "Kafka"));

        assertEquals(new TermCreation(kafka, TermOutcome.MATCHED), creation);
        assertEquals(List.of(), events);
    }

    @Test
    void variacao_devolve_o_existente_e_registra_o_sinonimo() {
        var creation = useCase.execute(new NewTerm(DictionaryCategory.TECHNOLOGY, null, "KAFKA"));

        assertEquals(TermOutcome.MATCHED, creation.outcome());
        assertEquals(List.of("KAFKA"), creation.term().synonyms());
        assertEquals(List.of("sinonimo:technology:kafka:KAFKA"), events);
    }

    @Test
    void variacao_com_sufixo_corresponde_ao_termo_existente() {
        var creation = useCase.execute(new NewTerm(DictionaryCategory.TECHNOLOGY, null, "kafkaDB"));

        assertEquals("technology:kafka", creation.term().id());
    }

    @Test
    void recusa_chave_em_uso_na_categoria_par() {
        var newTerm = new NewTerm(DictionaryCategory.FRAMEWORK, "kafka", "Kafka Streams");

        var erro = assertThrows(TermKeyInUseException.class, () -> useCase.execute(newTerm));

        assertEquals("technology:kafka", erro.existingId());
        assertEquals(List.of(), events);
    }

    @Test
    void aceita_a_mesma_chave_em_categoria_sem_espaco_compartilhado() {
        var creation = useCase.execute(new NewTerm(DictionaryCategory.LANGUAGE, "kafka", "Kafka Lang"));

        assertEquals(TermOutcome.CREATED, creation.outcome());
    }

    @Test
    void chave_duplicada_concorrente_devolve_o_termo_existente() {
        var winner = DictionaryTerm.newTerm(DictionaryCategory.TECHNOLOGY, "redis", "Redis");
        dictionary.simulateConcurrentWinner(winner);

        var creation = useCase.execute(new NewTerm(DictionaryCategory.TECHNOLOGY, null, "Redis"));

        assertEquals(new TermCreation(winner, TermOutcome.MATCHED), creation);
    }

    @Test
    void chave_duplicada_sem_termo_correspondente_e_recusada() {
        var other = DictionaryTerm.newTerm(DictionaryCategory.TECHNOLOGY, "other", "Other");
        dictionary.simulateConcurrentWinner(other);
        var newTerm = new NewTerm(DictionaryCategory.TECHNOLOGY, null, "Redis");

        assertThrows(TermKeyInUseException.class, () -> useCase.execute(newTerm));
    }
}
