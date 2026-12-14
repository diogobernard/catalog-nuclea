package com.nuclea.catalog.entrypoint.model.systems;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.nuclea.catalog.model.system.ChosenVersion;
import com.nuclea.catalog.model.system.PendingChoice;
import com.nuclea.catalog.model.system.ProductSystem;
import com.nuclea.catalog.model.system.SystemComponent;
import com.nuclea.catalog.usecase.system.SystemView;
import java.util.List;
import org.junit.jupiter.api.Test;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

class SystemModelTest {
    private static final ProductSystem SYSTEM = new ProductSystem("pcr", List.of(
        new SystemComponent("connector-cd-plugin", "3", List.of(new ChosenVersion("atlante", "2"))),
        new SystemComponent("db-firp-core", null, List.of())));

    @Test
    void request_converte_para_o_dominio_preservando_versao_e_stack() {
        var request = new SystemRequest("pcr", List.of(
            new SystemComponentRequest("connector-cd-plugin", "3", List.of(new ChosenVersionRequest("atlante", "2"))),
            new SystemComponentRequest("db-firp-core", null, null)));

        assertEquals(SYSTEM, request.toDomain());
    }

    @Test
    void request_sem_componentes_converte_para_sistema_vazio() {
        assertEquals(new ProductSystem("pcr", List.of()), new SystemRequest("pcr", null).toDomain());
    }

    @Test
    void response_converte_o_sistema_sem_pendencias() {
        var response = SystemResponse.fromDomain(SYSTEM);

        assertEquals("pcr", response.product());
        assertEquals(
            new SystemComponentResponse("connector-cd-plugin", "3", List.of(new ChosenVersionResponse("atlante", "2"))),
            response.components().get(0));
        assertEquals(new SystemComponentResponse("db-firp-core", null, List.of()), response.components().get(1));
        assertEquals(List.of(), response.pendingChoices());
    }

    @Test
    void response_inclui_as_escolhas_pendentes_da_visao() {
        var pending = new PendingChoice("db-firp-core", "spring-boot", List.of("3", "4"));

        var response = SystemResponse.fromDomain(new SystemView(SYSTEM, List.of(pending)));

        assertEquals("spring-boot", response.pendingChoices().get(0).technology());
        assertEquals(List.of("3", "4"), response.pendingChoices().get(0).availableVersions());
        assertEquals(2, response.components().size());
    }

    @Test
    void item_nulo_na_lista_de_componentes_e_recusado_na_leitura_do_json() {
        var mapper = JsonMapper.builder().build();

        assertThrows(JacksonException.class, () -> mapper.readValue("{\"product\":\"pcr\",\"components\":[null]}", SystemRequest.class));
    }

    @Test
    void item_nulo_no_stack_e_recusado_na_leitura_do_json() {
        var mapper = JsonMapper.builder().build();
        var json = "{\"product\":\"pcr\",\"components\":[{\"component\":\"a\",\"stack\":[null]}]}";

        assertThrows(JacksonException.class, () -> mapper.readValue(json, SystemRequest.class));
    }
}
