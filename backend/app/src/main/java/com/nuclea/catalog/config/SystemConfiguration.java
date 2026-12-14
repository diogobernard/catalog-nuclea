package com.nuclea.catalog.config;

import com.nuclea.catalog.gateway.FindComponentsGateway;
import com.nuclea.catalog.gateway.FindIntegrationsGateway;
import com.nuclea.catalog.gateway.FindProductGateway;
import com.nuclea.catalog.gateway.FindSystemGateway;
import com.nuclea.catalog.gateway.SaveSystemGateway;
import com.nuclea.catalog.usecase.system.CreateSystem;
import com.nuclea.catalog.usecase.system.CreateSystemUseCase;
import com.nuclea.catalog.usecase.system.FindSystem;
import com.nuclea.catalog.usecase.system.FindSystemUseCase;
import com.nuclea.catalog.usecase.system.UpdateSystem;
import com.nuclea.catalog.usecase.system.UpdateSystemUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class SystemConfiguration {
    @Bean
    CreateSystem createSystem(FindProductGateway products, FindComponentsGateway components, SaveSystemGateway systems) {
        return new CreateSystemUseCase(products, components, systems);
    }

    @Bean
    FindSystem findSystem(FindProductGateway products, FindSystemGateway systems, FindComponentsGateway components) {
        return new FindSystemUseCase(products, systems, components);
    }

    @Bean
    UpdateSystem updateSystem(
            FindProductGateway products,
            FindSystemGateway current,
            FindComponentsGateway components,
            FindIntegrationsGateway integrations,
            SaveSystemGateway systems) {
        return new UpdateSystemUseCase(products, current, components, integrations, systems);
    }
}
