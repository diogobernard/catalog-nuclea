package com.nuclea.catalog.usecase.integration;

import com.nuclea.catalog.model.dictionary.Resolution;
import com.nuclea.catalog.model.integration.Integration;

record PreparedIntegration(Integration integration, Resolution resolution) {
}
