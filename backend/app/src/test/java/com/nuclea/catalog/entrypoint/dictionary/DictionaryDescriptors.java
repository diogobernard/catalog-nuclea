package com.nuclea.catalog.entrypoint.dictionary;

import static org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath;

import java.util.stream.Stream;
import org.springframework.restdocs.payload.FieldDescriptor;
import org.springframework.restdocs.payload.JsonFieldType;

final class DictionaryDescriptors {
    private DictionaryDescriptors() {
    }

    static FieldDescriptor[] suggestion(String prefix) {
        return Stream.concat(Stream.of(identity(prefix)),
            Stream.of(fieldWithPath(prefix + "exact").type(JsonFieldType.BOOLEAN).description(
                "`true` quando o texto digitado é uma variação deste termo e será gravado como ele; "
                    + "a correspondência exata vem primeiro.")))
            .toArray(FieldDescriptor[]::new);
    }

    static FieldDescriptor[] term(String prefix) {
        return Stream.concat(Stream.of(identity(prefix)), Stream.of(
            fieldWithPath(prefix + "synonyms").type(JsonFieldType.ARRAY).optional()
                .description("Variações reconhecidas do termo; omitido até a primeira variação."),
            fieldWithPath(prefix + "active").type(JsonFieldType.BOOLEAN)
                .description("Sempre `true` nesta versão.")))
            .toArray(FieldDescriptor[]::new);
    }

    static FieldDescriptor[] creation() {
        return new FieldDescriptor[] {
            fieldWithPath("category").type(JsonFieldType.STRING)
                .description("`language`, `framework`, `technology`, `segmentation`, `sub-segmentation` ou `protocol`."),
            fieldWithPath("label").type(JsonFieldType.STRING)
                .description("Rótulo de 1 a 100 caracteres, sem a versão no texto."),
            fieldWithPath("key").type(JsonFieldType.STRING).optional()
                .description("Opcional, `^[a-z0-9-]+$`; derivada do rótulo quando ausente (`Spring Boot` vira `spring-boot`)."),
        };
    }

    private static FieldDescriptor[] identity(String prefix) {
        return new FieldDescriptor[] {
            fieldWithPath(prefix + "id").type(JsonFieldType.STRING).description("Identificador `categoria:chave`."),
            fieldWithPath(prefix + "category").type(JsonFieldType.STRING).description("Categoria do termo."),
            fieldWithPath(prefix + "key").type(JsonFieldType.STRING).description("Chave `^[a-z0-9-]+$`, gravada nos recursos."),
            fieldWithPath(prefix + "label").type(JsonFieldType.STRING).description("Rótulo de exibição."),
        };
    }
}
