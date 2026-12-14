package com.nuclea.catalog.support;

import static org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath;
import static org.springframework.restdocs.payload.PayloadDocumentation.subsectionWithPath;

import java.util.stream.Stream;
import org.springframework.restdocs.payload.FieldDescriptor;
import org.springframework.restdocs.payload.JsonFieldType;

public final class ProblemExtensionDescriptors {
    private ProblemExtensionDescriptors() {
    }

    public static FieldDescriptor[] with(FieldDescriptor... extensions) {
        return Stream.concat(Stream.of(ProblemDetailDescriptors.problemDetailFields()), Stream.of(extensions))
            .toArray(FieldDescriptor[]::new);
    }

    public static FieldDescriptor[] invalidRequest() {
        return with(
            fieldWithPath("errors[].field").type(JsonFieldType.STRING).optional()
                .description("Campo inválido, quando a falha é de um campo específico."),
            fieldWithPath("errors[].message").type(JsonFieldType.STRING).description("O que está inválido."));
    }

    public static FieldDescriptor[] unknownTerm() {
        return with(
            fieldWithPath("field").type(JsonFieldType.STRING).description("Campo do recurso com o valor sem termo."),
            fieldWithPath("categories").type(JsonFieldType.ARRAY).description("Categorias do dicionário consultadas."),
            fieldWithPath("value").type(JsonFieldType.STRING).description("Valor informado, sem correspondência."));
    }

    public static FieldDescriptor[] componentInUse() {
        return with(subsectionWithPath("usages").type(JsonFieldType.OBJECT)
            .description("Produtos e integrações que usam o componente (`component`, `products[]`, `integrations[]`)."));
    }
}
