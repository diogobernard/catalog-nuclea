package com.nuclea.catalog.config;

import com.nuclea.catalog.gateway.FindComponentsGateway;
import com.nuclea.catalog.gateway.FindIntegrationsGateway;
import com.nuclea.catalog.gateway.FindProductGateway;
import com.nuclea.catalog.gateway.FindSystemGateway;
import com.nuclea.catalog.usecase.graph.FindProductGraph;
import com.nuclea.catalog.usecase.graph.FindProductGraphUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class GraphConfiguration {
    @Bean
    FindProductGraph findProductGraph(
            FindProductGateway products,
            FindSystemGateway systems,
            FindComponentsGateway components,
            FindIntegrationsGateway integrations) {
        return new FindProductGraphUseCase(products, systems, components, integrations);
    }
}
