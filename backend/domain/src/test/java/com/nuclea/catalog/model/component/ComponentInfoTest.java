package com.nuclea.catalog.model.component;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

class ComponentInfoTest {
    @Test
    void converte_tipo_e_subtipo_pelo_valor() {
        assertEquals(ComponentType.MESSAGING, ComponentType.fromValue("messaging"));
        assertEquals(ComponentKind.NON_RELATIONAL, ComponentKind.fromValue("non-relational"));
        assertEquals(ComponentType.EXTERNAL, ComponentKind.PERSON.type());
        assertThrows(IllegalArgumentException.class, () -> ComponentType.fromValue("x"));
        assertThrows(IllegalArgumentException.class, () -> ComponentKind.fromValue("x"));
    }

    @Test
    void linguagem_exige_nome_e_versao() {
        assertThrows(IllegalArgumentException.class, () -> new Language("", "8"));
        assertThrows(IllegalArgumentException.class, () -> new Language("java", null));
    }

    @Test
    void aplicacao_recusa_linguagem_ausente_e_tecnologia_repetida() {
        assertThrows(NullPointerException.class, () -> new ApplicationInfo(null, List.of()));
        var java = new Language("java", "8");
        var repetida = List.<StackItem>of(new StackItem.FixedVersion("jboss", "8"), new StackItem.FixedVersion("jboss", "9"));
        assertThrows(IllegalArgumentException.class, () -> new ApplicationInfo(java, repetida));
    }

    @Test
    void aplicacao_sem_stack_tem_stack_vazia() {
        var info = new ApplicationInfo(new Language("java", "8"), null);

        assertEquals(List.of(), info.stack());
        assertEquals(ComponentType.APPLICATION, info.type());
    }

    @Test
    void banco_e_mensageria_derivam_o_tipo_do_subtipo() {
        assertEquals(ComponentType.DATABASE, new ResourceInfo("postgres", ComponentKind.RELATIONAL, "16").type());
        assertEquals(ComponentType.MESSAGING, new ResourceInfo("kafka", ComponentKind.TOPIC, "3").type());
        assertEquals(List.of(), new ResourceInfo("kafka", ComponentKind.TOPIC, "3").stack());
    }

    @Test
    void recurso_recusa_dados_invalidos() {
        assertThrows(IllegalArgumentException.class, () -> new ResourceInfo(" ", ComponentKind.QUEUE, "1"));
        assertThrows(NullPointerException.class, () -> new ResourceInfo("kafka", null, "1"));
        assertThrows(IllegalArgumentException.class, () -> new ResourceInfo("kafka", ComponentKind.QUEUE, ""));
        assertThrows(IllegalArgumentException.class, () -> new ResourceInfo("kafka", ComponentKind.PERSON, "1"));
    }

    @Test
    void elemento_externo_aceita_so_pessoa_ou_sistema() {
        var info = new ExternalInfo(ComponentKind.SYSTEM);

        assertEquals(ComponentType.EXTERNAL, info.type());
        assertEquals(List.of(), info.controlledValues());
        assertEquals(info, info.withResolvedValues(null));
        assertThrows(NullPointerException.class, () -> new ExternalInfo(null));
        assertThrows(IllegalArgumentException.class, () -> new ExternalInfo(ComponentKind.QUEUE));
    }
}
