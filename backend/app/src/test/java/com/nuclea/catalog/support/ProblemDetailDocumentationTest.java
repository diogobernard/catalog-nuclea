package com.nuclea.catalog.support;

import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document;
import static org.springframework.restdocs.mockmvc.RestDocumentationRequestBuilders.get;
import static org.springframework.restdocs.payload.PayloadDocumentation.responseFields;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.net.URI;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restdocs.test.autoconfigure.AutoConfigureRestDocs;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@Tag("integration")
@WebMvcTest(ProblemDetailDocumentationTest.ProbeController.class)
@AutoConfigureRestDocs
@Import({RestDocsConfiguration.class, ProblemDetailDocumentationTest.ProbeConfiguration.class})
class ProblemDetailDocumentationTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void documenta_o_envelope_de_erro_com_os_descritores_comuns() throws Exception {
        var result = mockMvc.perform(get("/componentes-de-teste/{name}", "db-firp-core"));

        result
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("component-not-found"))
            .andDo(document("errors/problem-detail", responseFields(ProblemDetailDescriptors.problemDetailFields())));
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class ProbeConfiguration {
        @Bean
        ProbeController probeController() {
            return new ProbeController();
        }
    }

    @RestController
    static class ProbeController {
        @GetMapping("/componentes-de-teste/{name}")
        ResponseEntity<ProblemDetail> find(@PathVariable String name) {
            var detail = "O componente " + name + " não existe.";
            ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, detail);
            problem.setTitle("Componente não encontrado");
            problem.setInstance(URI.create("/components/" + name));
            problem.setProperty("code", "component-not-found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problem);
        }
    }
}
