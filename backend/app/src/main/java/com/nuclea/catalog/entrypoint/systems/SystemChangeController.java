package com.nuclea.catalog.entrypoint.systems;

import com.nuclea.catalog.entrypoint.model.patch.JsonMergePatch;
import com.nuclea.catalog.entrypoint.model.patch.SystemMergePatch;
import com.nuclea.catalog.entrypoint.model.systems.SystemResponse;
import com.nuclea.catalog.usecase.system.UpdateSystem;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@RestController
@RequestMapping("/systems")
public class SystemChangeController {
    private final UpdateSystem updateSystem;
    private final JsonMapper mapper;

    public SystemChangeController(UpdateSystem updateSystem, JsonMapper mapper) {
        this.updateSystem = updateSystem;
        this.mapper = mapper;
    }

    @PatchMapping(value = "/{product}", consumes = {MediaType.APPLICATION_JSON_VALUE, JsonMergePatch.MEDIA_TYPE})
    public SystemResponse update(@PathVariable String product, @RequestBody JsonNode body) {
        return SystemResponse.fromDomain(updateSystem.execute(product, new SystemMergePatch(mapper, body)));
    }
}
