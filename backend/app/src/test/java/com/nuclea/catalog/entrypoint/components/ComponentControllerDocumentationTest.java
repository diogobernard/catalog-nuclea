package com.nuclea.catalog.entrypoint.components;

import static com.nuclea.catalog.support.EntrypointFixtures.aDatabase;
import static com.nuclea.catalog.support.EntrypointFixtures.aPerson;
import static com.nuclea.catalog.support.EntrypointFixtures.aQueue;
import static com.nuclea.catalog.support.EntrypointFixtures.anApplication;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.restdocs.headers.HeaderDocumentation.headerWithName;
import static org.springframework.restdocs.headers.HeaderDocumentation.responseHeaders;
import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.get;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.post;
import static org.springframework.restdocs.payload.PayloadDocumentation.requestFields;
import static org.springframework.restdocs.payload.PayloadDocumentation.responseFields;
import static org.springframework.restdocs.request.RequestDocumentation.parameterWithName;
import static org.springframework.restdocs.request.RequestDocumentation.pathParameters;
import static org.springframework.restdocs.request.RequestDocumentation.queryParameters;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.nuclea.catalog.model.component.CatalogComponent;
import com.nuclea.catalog.model.component.ComponentType;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.restdocs.payload.FieldDescriptor;

class ComponentControllerDocumentationTest extends ComponentDocumentationBase {
    private static final String LOCATION = "Location";

    private void documentCreation(String id, CatalogComponent created, String body, FieldDescriptor[] fields) throws Exception {
        when(createComponent.execute(any())).thenReturn(created);
        var result = mockMvc.perform(post("/components").contentType(MediaType.APPLICATION_JSON).content(body));
        result
            .andExpect(status().isCreated())
            .andExpect(header().string(LOCATION, "/components/" + created.name()))
            .andDo(document(id, requestFields(fields),
                responseHeaders(headerWithName(LOCATION).description("Caminho do componente criado.")),
                responseFields(fields)));
    }

    @Test
    void documenta_a_criacao_de_aplicacao_com_as_duas_formas_de_stack() throws Exception {
        String body = """
            {"name":"connector-cd-plugin","type":"application","description":"Conector de crédito e débito",
             "info":{"language":{"name":"java","version":"8"},
                     "stack":[{"name":"jboss","version":"8"},
                              {"name":"atlante","available_versions":["1","2","3"]}]}}""";

        documentCreation("components/criar-aplicacao", anApplication(), body, ComponentDescriptors.application(""));
    }

    @Test
    void documenta_a_criacao_de_banco_com_a_tecnologia_normalizada() throws Exception {
        String body = """
            {"name":"db-firp-core","type":"database","description":"Base transacional do FIRP",
             "info":{"technology":"postgres DB","kind":"relational","version":"16"}}""";

        documentCreation("components/criar-banco", aDatabase(), body, ComponentDescriptors.resource(""));
    }

    @Test
    void documenta_a_criacao_de_mensageria() throws Exception {
        String body = """
            {"name":"topic-firp-events","type":"messaging","info":{"technology":"kafka","kind":"topic","version":"3"}}""";

        documentCreation("components/criar-mensageria", aQueue(), body, ComponentDescriptors.resource(""));
    }

    @Test
    void documenta_a_criacao_de_elemento_externo() throws Exception {
        String body = """
            {"name":"cliente","type":"external","description":"Portador do cartão","info":{"kind":"person"}}""";

        documentCreation("components/criar-externo", aPerson(), body, ComponentDescriptors.external(""));
    }

    @Test
    void documenta_a_listagem_de_todos_os_componentes() throws Exception {
        when(listComponents.execute(null)).thenReturn(List.of(anApplication(), aDatabase()));

        var result = mockMvc.perform(get("/components"));

        result
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2))
            .andDo(document("components/listar-todos"));
    }

    @Test
    void documenta_a_listagem_por_tipo() throws Exception {
        when(listComponents.execute(ComponentType.DATABASE)).thenReturn(List.of(aDatabase()));

        var result = mockMvc.perform(get("/components").queryParam("type", "database"));

        result
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].info.kind").value("relational"))
            .andDo(document("components/listar",
                queryParameters(parameterWithName("type").description(
                    "Opcional: `application`, `database`, `messaging` ou `external`; outro valor gera `400`.")),
                responseFields(ComponentDescriptors.resource("[]."))));
    }

    @Test
    void documenta_a_consulta_de_componente_pelo_nome() throws Exception {
        when(findComponent.execute("connector-cd-plugin")).thenReturn(Optional.of(anApplication()));

        var result = mockMvc.perform(get("/components/{name}", "connector-cd-plugin"));

        result
            .andExpect(status().isOk())
            .andDo(document("components/consultar",
                pathParameters(parameterWithName("name").description("Nome do componente, que é o seu identificador.")),
                responseFields(ComponentDescriptors.application(""))));
    }
}
