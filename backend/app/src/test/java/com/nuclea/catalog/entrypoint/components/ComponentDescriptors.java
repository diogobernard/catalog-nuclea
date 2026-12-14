package com.nuclea.catalog.entrypoint.components;

import static org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath;

import java.util.stream.Stream;
import org.springframework.restdocs.payload.FieldDescriptor;
import org.springframework.restdocs.payload.JsonFieldType;

final class ComponentDescriptors {
    private ComponentDescriptors() {
    }

    static FieldDescriptor[] application(String prefix) {
        return join(common(prefix),
            fieldWithPath(prefix + "info.language.name").type(JsonFieldType.STRING)
                .description("Termo da categoria `language` do dicionário."),
            fieldWithPath(prefix + "info.language.version").type(JsonFieldType.STRING)
                .description("Versão da linguagem, em texto (`\"8\"` e `\"8.0\"` são versões diferentes)."),
            fieldWithPath(prefix + "info.stack[].name").type(JsonFieldType.STRING)
                .description("Termo das categorias `framework` ou `technology`; nunca carrega a versão."),
            fieldWithPath(prefix + "info.stack[].version").type(JsonFieldType.STRING).optional()
                .description("Versão fixa, igual em todos os produtos; exclui `available_versions`."),
            fieldWithPath(prefix + "info.stack[].available_versions").type(JsonFieldType.ARRAY).optional()
                .description("Versões entre as quais cada produto escolhe; ao menos uma, sem repetição; exclui `version`."));
    }

    static FieldDescriptor[] resource(String prefix) {
        return join(common(prefix),
            fieldWithPath(prefix + "info.technology").type(JsonFieldType.STRING)
                .description("Termo da categoria `technology` (`postgres`, `kafka`)."),
            fieldWithPath(prefix + "info.kind").type(JsonFieldType.STRING)
                .description("`relational` ou `non-relational` em banco; `queue` ou `topic` em mensageria."),
            fieldWithPath(prefix + "info.version").type(JsonFieldType.STRING)
                .description("Versão da tecnologia, em texto."));
    }

    static FieldDescriptor[] external(String prefix) {
        return join(common(prefix),
            fieldWithPath(prefix + "info.kind").type(JsonFieldType.STRING).description("`person` ou `system`."));
    }

    private static FieldDescriptor[] common(String prefix) {
        return new FieldDescriptor[] {
            fieldWithPath(prefix + "name").type(JsonFieldType.STRING)
                .description("Nome real do componente, identificador imutável, no formato `^[a-z0-9][a-z0-9._-]*$`."),
            fieldWithPath(prefix + "type").type(JsonFieldType.STRING)
                .description("`application`, `database`, `messaging` ou `external`."),
            fieldWithPath(prefix + "description").type(JsonFieldType.STRING).optional()
                .description("Texto livre; omitido quando não há descrição."),
        };
    }

    private static FieldDescriptor[] join(FieldDescriptor[] base, FieldDescriptor... extra) {
        return Stream.concat(Stream.of(base), Stream.of(extra)).toArray(FieldDescriptor[]::new);
    }
}
