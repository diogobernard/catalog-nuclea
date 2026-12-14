package com.nuclea.catalog.support;

import static org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath;

import java.util.Arrays;
import java.util.List;
import org.springframework.restdocs.payload.FieldDescriptor;
import org.springframework.restdocs.payload.JsonFieldType;

public final class ProblemFields {
    private ProblemFields() {
    }

    public static List<FieldDescriptor> withExtensions(FieldDescriptor... extensions) {
        var common = Arrays.asList(ProblemDetailDescriptors.problemDetailFields());
        return FieldLists.concat(common, Arrays.asList(extensions));
    }

    public static FieldDescriptor components() {
        return fieldWithPath("components").type(JsonFieldType.ARRAY).description("Nomes dos componentes envolvidos na recusa.");
    }

    public static FieldDescriptor[] errors() {
        return new FieldDescriptor[] {
            fieldWithPath("errors").type(JsonFieldType.ARRAY).description("Campos inválidos da requisição."),
            fieldWithPath("errors[].field").type(JsonFieldType.STRING).optional()
                .description("Campo inválido; ausente quando a recusa não é de um campo específico."),
            fieldWithPath("errors[].message").type(JsonFieldType.STRING).description("O que está errado no campo."),
        };
    }
}
