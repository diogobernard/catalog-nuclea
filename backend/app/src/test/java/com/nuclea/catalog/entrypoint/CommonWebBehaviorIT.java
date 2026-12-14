package com.nuclea.catalog.entrypoint;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.nuclea.catalog.entrypoint.model.patch.JsonMergePatch;
import com.nuclea.catalog.support.MongoIntegrationTest;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.JsonNode;

@AutoConfigureMockMvc
@Import(CommonWebBehaviorIT.ProbeConfiguration.class)
class CommonWebBehaviorIT extends MongoIntegrationTest {
    private static final String PATH = "/sonda";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void aceita_o_corpo_com_application_merge_patch_json() throws Exception {
        mockMvc.perform(patch(PATH).contentType(JsonMergePatch.MEDIA_TYPE).content("{\"label\":\"Pagamentos\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.label").value("Pagamentos"));
    }

    @Test
    void aceita_o_mesmo_corpo_com_application_json() throws Exception {
        mockMvc.perform(patch(PATH).contentType(MediaType.APPLICATION_JSON).content("{\"label\":\"Pagamentos\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.label").value("Pagamentos"));
    }

    @Test
    void omite_campos_nulos_ou_vazios_e_preserva_false_e_zero() throws Exception {
        mockMvc.perform(patch(PATH).contentType(JsonMergePatch.MEDIA_TYPE).content("{\"label\":\"a\"}"))
            .andExpect(jsonPath("$.description").doesNotExist())
            .andExpect(jsonPath("$.stack").doesNotExist())
            .andExpect(jsonPath("$.active").value(false))
            .andExpect(jsonPath("$.attempts").value(0));
    }

    @Test
    void libera_a_origem_do_frontend_com_os_metodos_e_o_header_location() throws Exception {
        mockMvc.perform(options(PATH)
                .header(HttpHeaders.ORIGIN, "http://localhost:5173")
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "PATCH")
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "Content-Type"))
            .andExpect(status().isOk())
            .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:5173"))
            .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS, "GET,POST,PATCH,DELETE"));
    }

    @Test
    void recusa_origem_que_nao_esta_liberada() throws Exception {
        mockMvc.perform(options(PATH)
                .header(HttpHeaders.ORIGIN, "http://outro.exemplo")
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "PATCH"))
            .andExpect(status().isForbidden());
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
        @PatchMapping(value = PATH, consumes = {MediaType.APPLICATION_JSON_VALUE, JsonMergePatch.MEDIA_TYPE})
        Probe patch(@RequestBody JsonNode body) {
            return new Probe(body.path("label").asString(), null, List.of(), false, 0);
        }
    }

    record Probe(String label, String description, List<String> stack, boolean active, int attempts) {
    }
}
