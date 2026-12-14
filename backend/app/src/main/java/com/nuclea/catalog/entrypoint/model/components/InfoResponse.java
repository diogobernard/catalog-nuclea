package com.nuclea.catalog.entrypoint.model.components;

import com.nuclea.catalog.model.component.ApplicationInfo;
import com.nuclea.catalog.model.component.ComponentInfo;
import com.nuclea.catalog.model.component.ExternalInfo;
import com.nuclea.catalog.model.component.ResourceInfo;
import java.util.List;

public record InfoResponse(
        LanguageResponse language,
        List<StackItemResponse> stack,
        String technology,
        String kind,
        String version) {

    public static InfoResponse fromDomain(ComponentInfo info) {
        return switch (info) {
            case ApplicationInfo application -> application(application);
            case ResourceInfo resource ->
                new InfoResponse(null, null, resource.technology(), resource.kind().value(), resource.version());
            case ExternalInfo external -> new InfoResponse(null, null, null, external.kind().value(), null);
        };
    }

    private static InfoResponse application(ApplicationInfo info) {
        List<StackItemResponse> stack = info.stack().stream().map(StackItemResponse::fromDomain).toList();
        return new InfoResponse(LanguageResponse.fromDomain(info.language()), stack, null, null, null);
    }
}
