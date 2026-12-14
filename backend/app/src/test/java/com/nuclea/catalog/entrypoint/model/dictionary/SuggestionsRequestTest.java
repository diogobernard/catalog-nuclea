package com.nuclea.catalog.entrypoint.model.dictionary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.nuclea.catalog.model.dictionary.DictionaryCategory;
import com.nuclea.catalog.usecase.dictionary.TermQuery;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class SuggestionsRequestTest {
    @Test
    void usa_o_limite_padrao_de_dez_sem_limit() {
        TermQuery query = new SuggestionsRequest(List.of("technology"), "post", null).toDomain();

        assertEquals(new TermQuery(Set.of(DictionaryCategory.TECHNOLOGY), "post", 10), query);
    }

    @Test
    void combina_categorias_repetidas() {
        TermQuery query = new SuggestionsRequest(List.of("framework", "technology"), "spr", "50").toDomain();

        assertEquals(Set.of(DictionaryCategory.FRAMEWORK, DictionaryCategory.TECHNOLOGY), query.categories());
        assertEquals(50, query.limit());
    }

    @Test
    void aceita_o_limite_minimo() {
        assertEquals(1, new SuggestionsRequest(List.of("language"), "j", "1").toDomain().limit());
    }

    @ParameterizedTest
    @NullAndEmptySource
    void recusa_consulta_sem_categoria(List<String> categories) {
        var request = new SuggestionsRequest(categories, "post", null);

        assertThrows(IllegalArgumentException.class, request::toDomain);
    }

    @Test
    void recusa_categoria_invalida() {
        var request = new SuggestionsRequest(List.of("cor"), "post", null);

        assertThrows(IllegalArgumentException.class, request::toDomain);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void recusa_prefixo_ausente_ou_em_branco(String prefix) {
        var request = new SuggestionsRequest(List.of("technology"), prefix, null);

        assertThrows(IllegalArgumentException.class, request::toDomain);
    }

    @Test
    void recusa_prefixo_com_mais_de_cem_caracteres() {
        var request = new SuggestionsRequest(List.of("technology"), "a".repeat(101), null);

        assertThrows(IllegalArgumentException.class, request::toDomain);
    }

    @Test
    void aceita_prefixo_com_cem_caracteres() {
        var request = new SuggestionsRequest(List.of("technology"), "a".repeat(100), null);

        assertEquals(100, request.toDomain().prefix().length());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "51", "-1", "dez", "1.5", ""})
    void recusa_limite_fora_da_faixa_ou_nao_numerico(String limit) {
        var request = new SuggestionsRequest(List.of("technology"), "post", limit);

        assertThrows(IllegalArgumentException.class, request::toDomain);
    }
}
