package com.nuclea.catalog.entrypoint.integrations;

import static org.springframework.restdocs.payload.PayloadDocumentation.fieldWithPath;

import com.nuclea.catalog.support.FieldLists;
import java.util.List;
import org.springframework.restdocs.payload.FieldDescriptor;
import org.springframework.restdocs.payload.JsonFieldType;

final class IntegrationFields {
    private IntegrationFields() {
    }

    static List<FieldDescriptor> request() {
        return List.of(
            fieldWithPath("product").type(JsonFieldType.STRING)
                .description("Sigla do produto. Origem e destino precisam estar no sistema dele; é imutável na edição."),
            fieldWithPath("origin_id").type(JsonFieldType.STRING)
                .description("Componente de origem, seguindo o fluxo dos dados (produtor → fila, fila → consumidor)."),
            fieldWithPath("destination_id").type(JsonFieldType.STRING)
                .description("Componente de destino, diferente da origem."),
            fieldWithPath("mode").type(JsonFieldType.STRING).description("`sync` ou `async`."),
            fieldWithPath("protocol").type(JsonFieldType.STRING).optional()
                .description("Opcional com banco ou mensageria. Termo da categoria `protocol` do dicionário, como `https`, `jdbc` ou `amqp`."),
            fieldWithPath("permission").type(JsonFieldType.STRING).optional()
                .description("`read` ou `write` (`write` inclui `read`). Obrigatória com banco; ausente nos demais casos."),
            fieldWithPath("description").type(JsonFieldType.STRING).optional()
                .description("Rótulo da seta no desenho C4."));
    }

    static List<FieldDescriptor> response() {
        var id = fieldWithPath("id").type(JsonFieldType.STRING).description("Identificador da integração, em hexadecimal.");
        return FieldLists.concat(List.of(id), request());
    }

    static List<FieldDescriptor> responseOfEach() {
        return response().stream().map(IntegrationFields::underList).toList();
    }

    private static FieldDescriptor underList(FieldDescriptor field) {
        var prefixed = fieldWithPath("[]." + field.getPath()).type(field.getType()).description(field.getDescription());
        return field.isOptional() ? prefixed.optional() : prefixed;
    }
}
