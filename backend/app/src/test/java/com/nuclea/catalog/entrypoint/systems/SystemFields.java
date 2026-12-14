package com.nuclea.catalog.entrypoint.systems;

import static org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath;

import com.nuclea.catalog.support.FieldLists;
import java.util.List;
import org.springframework.restdocs.payload.FieldDescriptor;
import org.springframework.restdocs.payload.JsonFieldType;

final class SystemFields {
    private SystemFields() {
    }

    static List<FieldDescriptor> components() {
        return List.of(
            fieldWithPath("components").type(JsonFieldType.ARRAY).optional()
                .description("Componentes do produto, sem repetição. Omitida enquanto o sistema não tem componentes."),
            fieldWithPath("components[].component").type(JsonFieldType.STRING)
                .description("Nome de um componente existente no catálogo."),
            fieldWithPath("components[].version").type(JsonFieldType.STRING).optional()
                .description("Versão da aplicação neste produto. Ausente, o componente fica sem versão no produto."),
            fieldWithPath("components[].stack").type(JsonFieldType.ARRAY).optional()
                .description("Versão escolhida para cada tecnologia do componente que tem `available_versions`."),
            fieldWithPath("components[].stack[].name").type(JsonFieldType.STRING)
                .description("Nome da tecnologia, igual ao item de stack do componente."),
            fieldWithPath("components[].stack[].version").type(JsonFieldType.STRING)
                .description("Versão escolhida pelo produto; precisa estar entre as `available_versions` do item."));
    }

    static List<FieldDescriptor> request() {
        return FieldLists.concat(List.of(product("Sigla do produto dono do sistema. Cada produto tem um só sistema.")), components());
    }

    static List<FieldDescriptor> response() {
        var withProduct = FieldLists.concat(List.of(product("Sigla do produto dono do sistema.")), components());
        return FieldLists.concat(withProduct, pending());
    }

    static List<FieldDescriptor> pending() {
        return List.of(
            fieldWithPath("pending_choices").type(JsonFieldType.ARRAY).optional()
                .description("Escolhas pendentes após a edição de um componente; omitida quando não há pendências."),
            fieldWithPath("pending_choices[].component").type(JsonFieldType.STRING).optional()
                .description("Componente que ganhou um item com versões disponíveis."),
            fieldWithPath("pending_choices[].technology").type(JsonFieldType.STRING).optional()
                .description("Tecnologia cuja versão o produto ainda precisa escolher."),
            fieldWithPath("pending_choices[].available_versions").type(JsonFieldType.ARRAY).optional()
                .description("Versões entre as quais o produto deve escolher."));
    }

    private static FieldDescriptor product(String description) {
        return fieldWithPath("product").type(JsonFieldType.STRING).description(description);
    }
}
