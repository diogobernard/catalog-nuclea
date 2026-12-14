package com.nuclea.catalog.usecase.dictionary;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.nuclea.catalog.model.dictionary.DictionaryCategory;
import com.nuclea.catalog.model.dictionary.DictionaryTerm;
import com.nuclea.catalog.support.FakeDictionary;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class FindAndListTermsUseCaseTest {
    private final DictionaryTerm kafka = DictionaryTerm.newTerm(DictionaryCategory.TECHNOLOGY, "kafka", "Kafka");
    private final DictionaryTerm redis = DictionaryTerm.newTerm(DictionaryCategory.TECHNOLOGY, "redis", "Redis");
    private final DictionaryTerm java = DictionaryTerm.newTerm(DictionaryCategory.LANGUAGE, "java", "Java");
    private final FakeDictionary dictionary = FakeDictionary.of(redis, kafka, java);

    @Test
    void consulta_o_termo_pelo_identificador() {
        assertEquals(Optional.of(kafka), new FindTermUseCase(dictionary).execute("technology:kafka"));
        assertEquals(Optional.empty(), new FindTermUseCase(dictionary).execute("technology:x"));
    }

    @Test
    void lista_os_termos_da_categoria_ordenados_pela_chave() {
        var terms = new ListTermsUseCase(dictionary).execute(DictionaryCategory.TECHNOLOGY);

        assertEquals(List.of(kafka, redis), terms);
    }
}
