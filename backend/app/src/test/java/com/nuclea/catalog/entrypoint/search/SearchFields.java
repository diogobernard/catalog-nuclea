package com.nuclea.catalog.entrypoint.search;

import static org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath;

import java.util.List;
import org.springframework.restdocs.payload.FieldDescriptor;
import org.springframework.restdocs.payload.JsonFieldType;

final class SearchFields {
    private SearchFields() {
    }

    static List<FieldDescriptor> result() {
        return List.of(
            fieldWithPath("items").type(JsonFieldType.ARRAY)
                .description("Um item por par (produto, componente), ordenado por produto e componente."),
            fieldWithPath("items[].product").type(JsonFieldType.STRING).optional()
                .description("Sigla do produto; ausente para um componente que não está em nenhum sistema."),
            fieldWithPath("items[].component").type(JsonFieldType.STRING).description("Nome do componente."),
            fieldWithPath("items[].type").type(JsonFieldType.STRING).description("Tipo do componente."),
            fieldWithPath("items[].technologies").type(JsonFieldType.ARRAY).optional()
                .description("Com filtro de tecnologia, só as que casam; sem filtro, todas."),
            fieldWithPath("items[].technologies[].name").type(JsonFieldType.STRING).description("Chave da tecnologia."),
            fieldWithPath("items[].technologies[].version").type(JsonFieldType.STRING).optional()
                .description("Versão da tecnologia; ausente quando só um produto a escolhe e o componente está fora de qualquer sistema."),
            fieldWithPath("items[].technologies[].source").type(JsonFieldType.STRING)
                .description("Origem da versão: `component` (fixa no componente) ou `product` (escolhida no produto)."));
    }
}
