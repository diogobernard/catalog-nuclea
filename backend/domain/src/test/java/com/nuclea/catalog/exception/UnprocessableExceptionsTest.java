package com.nuclea.catalog.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.nuclea.catalog.model.dictionary.ControlledValue;
import com.nuclea.catalog.model.dictionary.DictionaryCategory;
import com.nuclea.catalog.model.system.PendingChoice;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class UnprocessableExceptionsTest {
    @Test
    void produto_e_componentes_inexistentes() {
        assertEquals("O produto x não existe. Cadastre o produto antes de criar o sistema ou a integração.",
            new UnknownProductException("x").getMessage());
        var unknown = new UnknownComponentsException(List.of("a", "b"));
        assertEquals("Componentes inexistentes: a, b. Cadastre-os antes de incluí-los no sistema.", unknown.getMessage());
        assertEquals(List.of("a", "b"), unknown.components());
        var repeated = new DuplicateSystemComponentException(List.of("a"));
        assertEquals("Componentes repetidos no sistema: a. Informe cada componente uma única vez.", repeated.getMessage());
        assertEquals(List.of("a"), repeated.components());
    }

    @Test
    void escolha_de_versao_ausente_lista_cada_pendencia() {
        var erro = new MissingVersionChoiceException(List.of(
            new PendingChoice("connector-cd-plugin", "atlante", List.of("1", "2", "3")),
            new PendingChoice("outro", "jdk", List.of("8"))));

        assertEquals("Escolha a versão do atlante para o componente connector-cd-plugin. Versões disponíveis: 1, 2, 3. "
            + "Escolha a versão do jdk para o componente outro. Versões disponíveis: 8.", erro.getMessage());
        assertEquals(2, erro.pending().size());
    }

    @Test
    void integracao_fora_do_produto_e_permissao() {
        var erro = new IntegrationOutsideProductException("pcr", List.of("a", "b"));

        assertEquals("Componentes fora do sistema do produto pcr: a, b. Inclua-os no sistema antes de criar a integração.",
            erro.getMessage());
        assertEquals(List.of("a", "b"), erro.components());
        assertEquals("Informe a permissão (read ou write) da integração com banco de dados.",
            InvalidPermissionException.required().getMessage());
    }

    @Test
    void termo_desconhecido_ordena_as_categorias() {
        var value = new ControlledValue("info.stack[].name", Set.of(DictionaryCategory.TECHNOLOGY, DictionaryCategory.FRAMEWORK), "kafka");

        var erro = new UnknownDictionaryTermException(value);

        assertEquals("O valor \"kafka\" não existe no dicionário (categorias: framework, technology). "
            + "Escolha uma sugestão ou salve-o como termo novo.", erro.getMessage());
        assertEquals(List.of(DictionaryCategory.FRAMEWORK, DictionaryCategory.TECHNOLOGY), erro.categories());
    }
}
