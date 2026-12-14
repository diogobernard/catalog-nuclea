package com.nuclea.catalog.support;

import static org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath;

import org.springframework.restdocs.payload.FieldDescriptor;
import org.springframework.restdocs.payload.JsonFieldType;

public final class ProblemDetailDescriptors {
    private ProblemDetailDescriptors() {
    }

    public static FieldDescriptor[] problemDetailFields() {
        return new FieldDescriptor[] {
            fieldWithPath("type").type(JsonFieldType.STRING).optional()
                .description("Tipo do problema; ausente quando só o `code` o identifica."),
            fieldWithPath("title").type(JsonFieldType.STRING).description("Resumo curto da recusa."),
            fieldWithPath("status").type(JsonFieldType.NUMBER).description("Status HTTP da resposta."),
            fieldWithPath("detail").type(JsonFieldType.STRING)
                .description("O que impediu a ação e como resolver, em português."),
            fieldWithPath("instance").type(JsonFieldType.STRING).description("Caminho da requisição recusada."),
            fieldWithPath("code").type(JsonFieldType.STRING)
                .description("Código estável da recusa, como `component-in-use`."),
        };
    }
}
