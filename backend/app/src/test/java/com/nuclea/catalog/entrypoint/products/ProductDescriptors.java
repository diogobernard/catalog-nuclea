package com.nuclea.catalog.entrypoint.products;

import static org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath;

import org.springframework.restdocs.payload.FieldDescriptor;
import org.springframework.restdocs.payload.JsonFieldType;

final class ProductDescriptors {
    private static final String NAME = "Sigla do produto, identificador imutável, no formato `^[a-z0-9-]+$`.";
    private static final String LABEL = "Nome de exibição, editável.";
    private static final String SEGMENTATION =
        "Chave de um termo da categoria `segmentation`; variações do termo são normalizadas.";
    private static final String SUB_SEGMENTATION =
        "Chave de um termo da categoria `sub-segmentation`, independente da segmentação.";

    private ProductDescriptors() {
    }

    static FieldDescriptor[] response(String prefix) {
        return new FieldDescriptor[] {
            fieldWithPath(prefix + "name").type(JsonFieldType.STRING).description(NAME),
            fieldWithPath(prefix + "label").type(JsonFieldType.STRING).description(LABEL),
            fieldWithPath(prefix + "segmentation").type(JsonFieldType.STRING).description(SEGMENTATION),
            fieldWithPath(prefix + "sub_segmentation").type(JsonFieldType.STRING).description(SUB_SEGMENTATION),
            fieldWithPath(prefix + "active").type(JsonFieldType.BOOLEAN)
                .description("`false` quando o produto está desativado; sempre presente."),
        };
    }

    static FieldDescriptor[] creation() {
        return new FieldDescriptor[] {
            fieldWithPath("name").type(JsonFieldType.STRING).description(NAME),
            fieldWithPath("label").type(JsonFieldType.STRING).description(LABEL),
            fieldWithPath("segmentation").type(JsonFieldType.STRING).description(SEGMENTATION),
            fieldWithPath("sub_segmentation").type(JsonFieldType.STRING).description(SUB_SEGMENTATION),
            fieldWithPath("active").type(JsonFieldType.BOOLEAN).optional()
                .description("Opcional; o padrão é `true`."),
        };
    }
}
