package com.nuclea.catalog.entrypoint.model.systems;

import com.nuclea.catalog.model.system.SystemComponent;
import java.util.List;

public record SystemComponentResponse(String component, String version, List<ChosenVersionResponse> stack) {
    public static SystemComponentResponse fromDomain(SystemComponent item) {
        List<ChosenVersionResponse> choices = item.stack().stream().map(ChosenVersionResponse::fromDomain).toList();
        return new SystemComponentResponse(item.component(), item.version(), choices);
    }
}
