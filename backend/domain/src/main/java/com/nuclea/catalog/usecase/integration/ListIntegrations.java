package com.nuclea.catalog.usecase.integration;

import com.nuclea.catalog.model.integration.Integration;
import java.util.List;

public interface ListIntegrations {
    List<Integration> execute(String product);
}
