package com.nuclea.catalog.entrypoint;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import com.nuclea.catalog.support.LogCapture;
import com.nuclea.catalog.support.MongoIntegrationTest;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@AutoConfigureMockMvc
class HealthLoggingIT extends MongoIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void consulta_ao_health_nao_gera_log_em_nenhum_nivel() throws Exception {
        Logger application = (Logger) LoggerFactory.getLogger("com.nuclea");
        application.setLevel(Level.ALL);
        try (LogCapture logs = LogCapture.ofRoot()) {
            mockMvc.perform(get("/actuator/health")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("UP"));
            mockMvc.perform(get("/actuator/health?detalhe=1")).andExpect(status().isOk());
            mockMvc.perform(get("/actuator/health/readiness")).andReturn();

            assertEquals(List.of(), logs.messages());
        } finally {
            application.setLevel(null);
        }
    }
}
