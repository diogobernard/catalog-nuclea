package com.nuclea.catalog.entrypoint.graph;

import static org.mockito.Mockito.when;
import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.get;
import static org.springframework.restdocs.payload.PayloadDocumentation.responseFields;
import static org.springframework.restdocs.request.RequestDocumentation.parameterWithName;
import static org.springframework.restdocs.request.RequestDocumentation.pathParameters;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.nuclea.catalog.model.component.ComponentKind;
import com.nuclea.catalog.model.component.ComponentType;
import com.nuclea.catalog.model.graph.GraphEdge;
import com.nuclea.catalog.model.graph.GraphNode;
import com.nuclea.catalog.model.graph.ProductGraph;
import com.nuclea.catalog.model.graph.TechnologyVersion;
import com.nuclea.catalog.model.graph.VersionSource;
import com.nuclea.catalog.model.integration.IntegrationMode;
import com.nuclea.catalog.model.integration.Permission;
import com.nuclea.catalog.model.product.Product;
import com.nuclea.catalog.support.ProblemFields;
import com.nuclea.catalog.support.RestDocsConfiguration;
import com.nuclea.catalog.usecase.graph.FindProductGraph;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restdocs.test.autoconfigure.AutoConfigureRestDocs;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@Tag("integration")
@WebMvcTest(GraphController.class)
@AutoConfigureRestDocs
@Import(RestDocsConfiguration.class)
class GraphControllerDocumentationTest {
    private static final Product PCR = new Product("pcr", "Pagamentos com Cartão", "pagamentos", "cartoes", true);
    private static final String NAME_PARAMETER = "Sigla do produto.";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FindProductGraph findProductGraph;

    private static ProductGraph completeGraph(Product product) {
        var person = new GraphNode("cliente", ComponentType.EXTERNAL, ComponentKind.PERSON, "Portador do cartão", null, List.of());
        var application = new GraphNode("connector-cd-plugin", ComponentType.APPLICATION, null, "Conector de crédito e débito", "3", List.of(
            new TechnologyVersion("java", "8", VersionSource.FIXED_IN_COMPONENT),
            new TechnologyVersion("atlante", "2", VersionSource.CHOSEN_IN_PRODUCT)));
        var database = new GraphNode("db-firp-core", ComponentType.DATABASE, ComponentKind.RELATIONAL, "Base transacional do FIRP", null, List.of(
            new TechnologyVersion("postgres", "16", VersionSource.FIXED_IN_COMPONENT)));
        var edge = new GraphEdge("6763a1f0c2b4e91a5d0f1a20", "connector-cd-plugin", "db-firp-core",
            IntegrationMode.SYNC, "jdbc", Permission.WRITE, "Grava as transações");
        var withoutLabel = new GraphEdge("6763a1f0c2b4e91a5d0f1a21", "cliente", "connector-cd-plugin",
            IntegrationMode.SYNC, "https", null, null);
        return new ProductGraph(product, List.of(person, application, database), List.of(edge, withoutLabel));
    }

    @Test
    void documenta_o_grafo_completo_com_nos_e_arestas() throws Exception {
        when(findProductGraph.execute("pcr")).thenReturn(Optional.of(completeGraph(PCR)));

        var result = mockMvc.perform(get("/products/{name}/graph", "pcr"));

        result
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nodes[0].kind").value("person"))
            .andExpect(jsonPath("$.nodes[1].kind").doesNotExist())
            .andExpect(jsonPath("$.nodes[1].technologies[1].source").value("product"))
            .andExpect(jsonPath("$.edges[1].permission").doesNotExist())
            .andDo(document(
                "graph/consultar",
                pathParameters(parameterWithName("name").description(NAME_PARAMETER)),
                responseFields(GraphFields.graph())));
    }

    @Test
    void documenta_o_grafo_do_produto_sem_sistema_so_com_o_produto() throws Exception {
        var sgr = new Product("sgr", "Seguros", "seguros", "vida", true);
        when(findProductGraph.execute("sgr")).thenReturn(Optional.of(new ProductGraph(sgr, List.of(), List.of())));

        var result = mockMvc.perform(get("/products/{name}/graph", "sgr"));

        result
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nodes").doesNotExist())
            .andExpect(jsonPath("$.edges").doesNotExist())
            .andDo(document("graph/consultar-sem-sistema", responseFields(GraphFields.product())));
    }

    @Test
    void documenta_o_grafo_de_produto_desativado_com_o_aviso_no_produto() throws Exception {
        var inactive = new Product("pcr", "Pagamentos com Cartão", "pagamentos", "cartoes", false);
        when(findProductGraph.execute("pcr")).thenReturn(Optional.of(completeGraph(inactive)));

        mockMvc.perform(get("/products/{name}/graph", "pcr"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.product.active").value(false))
            .andExpect(jsonPath("$.nodes.length()").value(3));
    }

    @Test
    void documenta_a_recusa_de_produto_inexistente() throws Exception {
        when(findProductGraph.execute("xyz")).thenReturn(Optional.empty());

        mockMvc.perform(get("/products/{name}/graph", "xyz"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("product-not-found"))
            .andDo(document("graph/consultar-inexistente", responseFields(ProblemFields.withExtensions())));
    }
}
