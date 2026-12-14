package com.nuclea.catalog.usecase.validations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.nuclea.catalog.exception.UnknownDictionaryTermException;
import com.nuclea.catalog.gateway.FindDictionaryTermGateway;
import com.nuclea.catalog.model.dictionary.ControlledValue;
import com.nuclea.catalog.model.dictionary.DictionaryCategory;
import com.nuclea.catalog.model.dictionary.DictionaryTerm;
import com.nuclea.catalog.model.dictionary.MatchPrefix;
import com.nuclea.catalog.model.dictionary.NewSynonym;
import com.nuclea.catalog.model.dictionary.Synonym;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ControlledValueResolverTest {
    private static final Set<DictionaryCategory> TECH = Set.of(DictionaryCategory.TECHNOLOGY);
    private static final Set<DictionaryCategory> STACK = Set.of(DictionaryCategory.FRAMEWORK, DictionaryCategory.TECHNOLOGY);

    private final List<DictionaryTerm> terms = List.of(
        DictionaryTerm.newTerm(DictionaryCategory.TECHNOLOGY, "postgres", "PostgreSQL"),
        DictionaryTerm.newTerm(DictionaryCategory.FRAMEWORK, "spring-boot", "Spring Boot"));
    private final ControlledValueResolver resolver = new ControlledValueResolver(new FakeDictionary(terms));

    @Test
    void resolve_variacoes_e_lista_os_sinonimos_novos() {
        var value = new ControlledValue("info.technology", TECH, "postgresDB");

        var resolution = resolver.resolve(List.of(value));

        assertEquals("postgres", resolution.keyOf(value));
        assertEquals(List.of(new NewSynonym("technology:postgres", new Synonym("postgresDB"))), resolution.synonyms());
    }

    @Test
    void nao_lista_sinonimo_quando_o_texto_e_a_chave() {
        var value = new ControlledValue("info.technology", TECH, "postgres");

        assertEquals(List.of(), resolver.resolve(List.of(value)).synonyms());
    }

    @Test
    void consulta_framework_e_technology_no_item_de_stack() {
        var value = new ControlledValue("info.stack[].name", STACK, "Spring Boot");

        var resolution = resolver.resolve(List.of(value));

        assertEquals("spring-boot", resolution.keyOf(value));
        assertEquals(List.of(), resolution.synonyms().stream().filter(s -> s.synonym().value().isEmpty()).toList());
    }

    @Test
    void nao_repete_o_mesmo_sinonimo() {
        var first = new ControlledValue("info.technology", TECH, "POSTGRES");
        var second = new ControlledValue("info.stack[].name", STACK, "POSTGRES");

        assertEquals(1, resolver.resolve(List.of(first, second)).synonyms().size());
    }

    @Test
    void recusa_valor_sem_termo_informando_campo_e_categorias() {
        var value = new ControlledValue("info.technology", TECH, "postgis");

        var erro = assertThrows(UnknownDictionaryTermException.class, () -> resolver.resolve(List.of(value)));

        assertEquals("info.technology", erro.field());
        assertEquals("postgis", erro.value());
        assertEquals(List.of(DictionaryCategory.TECHNOLOGY), erro.categories());
    }

    private record FakeDictionary(List<DictionaryTerm> terms) implements FindDictionaryTermGateway {
        @Override
        public Optional<DictionaryTerm> findByMatchKey(Set<DictionaryCategory> categories, String matchKey) {
            return terms.stream()
                .filter(term -> categories.contains(term.category()))
                .filter(term -> term.matchKeys().contains(matchKey))
                .findFirst();
        }

        @Override
        public List<DictionaryTerm> suggest(Set<DictionaryCategory> categories, MatchPrefix prefix, int limit) {
            return List.of();
        }

        @Override
        public Optional<DictionaryTerm> findById(String id) {
            return Optional.empty();
        }

        @Override
        public List<DictionaryTerm> list(DictionaryCategory category) {
            return List.of();
        }
    }
}
