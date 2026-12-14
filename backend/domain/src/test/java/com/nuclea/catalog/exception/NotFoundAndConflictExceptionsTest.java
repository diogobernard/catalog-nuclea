package com.nuclea.catalog.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.nuclea.catalog.model.component.ComponentUsages;
import com.nuclea.catalog.model.component.IntegrationRef;
import com.nuclea.catalog.model.component.ProductRef;
import com.nuclea.catalog.model.integration.IntegrationKey;
import java.util.List;
import org.junit.jupiter.api.Test;

class NotFoundAndConflictExceptionsTest {
    private static final ProductRef PCR = new ProductRef("pcr", "Pagamentos", true);
    private static final IntegrationRef LINK = new IntegrationRef("1", "pcr", "a", "db-firp-core");

    @Test
    void recusas_de_recurso_inexistente_dizem_o_que_fazer() {
        assertEquals("O produto pcr não existe. Cadastre-o ou confira a sigla informada.", new ProductNotFoundException("pcr").getMessage());
        assertEquals("O componente x não existe. Cadastre-o ou confira o nome informado.", new ComponentNotFoundException("x").getMessage());
        assertEquals("O produto pcr ainda não tem sistema. Crie o sistema do produto antes de consultá-lo ou alterá-lo.",
            new SystemNotFoundException("pcr").getMessage());
        assertEquals("A integração 1 não existe. Confira o identificador informado.", new IntegrationNotFoundException("1").getMessage());
        assertEquals("O termo technology:x não existe no dicionário. Confira o identificador ou crie o termo.",
            new TermNotFoundException("technology:x").getMessage());
    }

    @Test
    void nomes_em_uso_preservam_a_causa() {
        var cause = new IllegalStateException("duplicado");

        assertEquals("A sigla pcr já está cadastrada. Escolha outra sigla ou edite o produto existente.",
            new ProductNameInUseException("pcr").getMessage());
        assertEquals(cause, new ProductNameInUseException("pcr", cause).getCause());
        assertEquals("O nome x já está em uso por outro componente. Escolha outro nome ou edite o componente existente.",
            new ComponentNameInUseException("x").getMessage());
        assertEquals(cause, new ComponentNameInUseException("x", cause).getCause());
        assertEquals(cause, new SystemAlreadyExistsException("pcr", cause).getCause());
        assertEquals("O produto pcr já tem um sistema. Edite o sistema existente em vez de criar outro.",
            new SystemAlreadyExistsException("pcr").getMessage());
    }

    @Test
    void componente_em_uso_informa_produto_e_integracao() {
        var erro = new ComponentInUseException(new ComponentUsages("db-firp-core", List.of(PCR), List.of(LINK)));

        assertEquals("O componente db-firp-core é usado pelo produto pcr e por 1 integração. "
            + "Remova-o do sistema e exclua as integrações antes de excluí-lo.", erro.getMessage());
        assertEquals("db-firp-core", erro.usages().component());
    }

    @Test
    void componente_em_uso_trata_plural_e_usos_isolados() {
        var outro = new ProductRef("sgr", "Outro", true);

        assertEquals("O componente c é usado pelos produtos pcr, sgr. Remova-o do sistema e exclua as integrações antes de excluí-lo.",
            new ComponentInUseException(new ComponentUsages("c", List.of(PCR, outro), List.of())).getMessage());
        assertEquals("O componente c é usado por 2 integrações. Remova-o do sistema e exclua as integrações antes de excluí-lo.",
            new ComponentInUseException(new ComponentUsages("c", List.of(), List.of(LINK, LINK))).getMessage());
    }

    @Test
    void versao_escolhida_em_uso_lista_os_produtos() {
        var erro = new ChosenVersionInUseException("atlante", "2", List.of("pcr", "sgr"));

        assertEquals("A versão 2 do atlante foi escolhida pelos produtos pcr, sgr. "
            + "Mantenha a versão disponível ou altere a escolha desses produtos antes de removê-la.", erro.getMessage());
        assertEquals("atlante", erro.technology());
        assertEquals("2", erro.version());
        assertEquals(List.of("pcr", "sgr"), erro.products());
    }

    @Test
    void componente_com_integracoes_e_integracao_repetida() {
        var erro = new ComponentHasIntegrationsException("pcr", "db-firp-core", List.of(LINK));
        var key = new IntegrationKey("pcr", "a", "b");

        assertEquals("O componente db-firp-core participa de 1 integração(ões) do produto pcr. "
            + "Exclua essas integrações antes de retirá-lo do sistema.", erro.getMessage());
        assertEquals(List.of(LINK), erro.integrations());
        assertEquals("Já existe uma integração de a para b no produto pcr. Edite a integração existente em vez de criar outra.",
            new DuplicateIntegrationException(key).getMessage());
        assertEquals(erro, new DuplicateIntegrationException(key, erro).getCause());
    }

    @Test
    void produto_desativado_e_chave_de_termo_em_uso() {
        assertEquals("O produto pcr está desativado. Reative-o antes de alterar o sistema ou as integrações.",
            new ProductInactiveException("pcr").getMessage());
        var erro = new TermKeyInUseException("spring", "framework:spring");

        assertEquals("A chave spring já é usada pelo termo framework:spring. Use o termo existente ou informe outra chave.",
            erro.getMessage());
        assertEquals("framework:spring", erro.existingId());
    }
}
