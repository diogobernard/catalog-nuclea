package com.nuclea.catalog.usecase.integration;

import com.nuclea.catalog.model.integration.Integration;
import java.util.Optional;

public interface FindIntegration {
    Optional<Integration> execute(String id);
}
