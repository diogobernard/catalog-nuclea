package com.nuclea.catalog.entrypoint.graph;

import static org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath;

import com.nuclea.catalog.support.FieldLists;
import java.util.List;
import org.springframework.restdocs.payload.FieldDescriptor;
import org.springframework.restdocs.payload.JsonFieldType;

final class GraphFields {
    private GraphFields() {
    }

    static List<FieldDescriptor> product() {
        return List.of(
            fieldWithPath("product").type(JsonFieldType.OBJECT).description("Produto completo, incluindo `active`."),
            fieldWithPath("product.name").type(JsonFieldType.STRING).description("Sigla do produto."),
            fieldWithPath("product.label").type(JsonFieldType.STRING).description("Nome de exibição do produto."),
            fieldWithPath("product.segmentation").type(JsonFieldType.STRING).description("Chave de segmentação do dicionário."),
            fieldWithPath("product.sub_segmentation").type(JsonFieldType.STRING)
                .description("Chave de subsegmentação do dicionário."),
            fieldWithPath("product.active").type(JsonFieldType.BOOLEAN)
                .description("`false` quando o produto está desativado; o desenho continua disponível e exibe um aviso."));
    }

    static List<FieldDescriptor> nodes() {
        return List.of(
            fieldWithPath("nodes").type(JsonFieldType.ARRAY).optional()
                .description("Componentes do sistema, ordenados por nome. Omitida quando o produto não tem componentes."),
            fieldWithPath("nodes[].name").type(JsonFieldType.STRING).description("Nome do componente."),
            fieldWithPath("nodes[].type").type(JsonFieldType.STRING)
                .description("`application`, `database`, `messaging` ou `external`."),
            fieldWithPath("nodes[].kind").type(JsonFieldType.STRING).optional()
                .description("Subtipo: `relational` ou `non-relational`, `queue` ou `topic`, `person` ou `system`. Ausente em `application`."),
            fieldWithPath("nodes[].description").type(JsonFieldType.STRING).optional().description("Descrição do componente."),
            fieldWithPath("nodes[].version").type(JsonFieldType.STRING).optional()
                .description("Versão da aplicação neste produto."),
            fieldWithPath("nodes[].technologies").type(JsonFieldType.ARRAY).optional()
                .description("Linguagem, stack e tecnologia do componente; omitida em elementos externos."),
            fieldWithPath("nodes[].technologies[].name").type(JsonFieldType.STRING).description("Chave da tecnologia."),
            fieldWithPath("nodes[].technologies[].version").type(JsonFieldType.STRING).optional()
                .description("Versão da tecnologia; ausente enquanto a escolha do produto está pendente."),
            fieldWithPath("nodes[].technologies[].source").type(JsonFieldType.STRING)
                .description("Origem da versão: `component` (fixa no componente) ou `product` (escolhida no produto)."));
    }

    static List<FieldDescriptor> edges() {
        return List.of(
            fieldWithPath("edges").type(JsonFieldType.ARRAY).optional()
                .description("Integrações do produto. Omitida quando não há nenhuma."),
            fieldWithPath("edges[].id").type(JsonFieldType.STRING).description("Identificador da integração."),
            fieldWithPath("edges[].origin_id").type(JsonFieldType.STRING).description("Componente de origem."),
            fieldWithPath("edges[].destination_id").type(JsonFieldType.STRING).description("Componente de destino."),
            fieldWithPath("edges[].mode").type(JsonFieldType.STRING).description("`sync` ou `async`."),
            fieldWithPath("edges[].protocol").type(JsonFieldType.STRING).optional().description("Protocolo da integração."),
            fieldWithPath("edges[].permission").type(JsonFieldType.STRING).optional()
                .description("`read` ou `write`; só em integrações com banco."),
            fieldWithPath("edges[].description").type(JsonFieldType.STRING).optional()
                .description("Rótulo da seta no desenho."));
    }

    static List<FieldDescriptor> graph() {
        return FieldLists.concat(FieldLists.concat(product(), nodes()), edges());
    }
}
