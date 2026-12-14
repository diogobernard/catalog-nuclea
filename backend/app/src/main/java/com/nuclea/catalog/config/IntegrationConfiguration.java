package com.nuclea.catalog.config;

import com.nuclea.catalog.gateway.DeleteIntegrationGateway;
import com.nuclea.catalog.gateway.FindComponentsGateway;
import com.nuclea.catalog.gateway.FindDictionaryTermGateway;
import com.nuclea.catalog.gateway.FindIntegrationsGateway;
import com.nuclea.catalog.gateway.FindProductGateway;
import com.nuclea.catalog.gateway.FindSystemGateway;
import com.nuclea.catalog.gateway.SaveDictionaryTermGateway;
import com.nuclea.catalog.gateway.SaveIntegrationGateway;
import com.nuclea.catalog.usecase.integration.CreateIntegration;
import com.nuclea.catalog.usecase.integration.CreateIntegrationUseCase;
import com.nuclea.catalog.usecase.integration.DeleteIntegration;
import com.nuclea.catalog.usecase.integration.DeleteIntegrationUseCase;
import com.nuclea.catalog.usecase.integration.FindIntegration;
import com.nuclea.catalog.usecase.integration.FindIntegrationUseCase;
import com.nuclea.catalog.usecase.integration.IntegrationChecks;
import com.nuclea.catalog.usecase.integration.IntegrationRules;
import com.nuclea.catalog.usecase.integration.ListIntegrations;
import com.nuclea.catalog.usecase.integration.ListIntegrationsUseCase;
import com.nuclea.catalog.usecase.integration.UpdateIntegration;
import com.nuclea.catalog.usecase.integration.UpdateIntegrationUseCase;
import com.nuclea.catalog.usecase.validations.ControlledValueResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class IntegrationConfiguration {
    @Bean
    IntegrationChecks integrationChecks(
            IntegrationRules rules, FindDictionaryTermGateway found, SaveDictionaryTermGateway saved) {
        return new IntegrationChecks(rules, new ControlledValueResolver(found), saved);
    }

    @Bean
    IntegrationRules integrationRules(
            FindProductGateway products, FindSystemGateway systems, FindComponentsGateway components) {
        return new IntegrationRules(products, systems, components);
    }

    @Bean
    CreateIntegration createIntegration(IntegrationChecks checks, SaveIntegrationGateway integrations) {
        return new CreateIntegrationUseCase(checks, integrations);
    }

    @Bean
    UpdateIntegration updateIntegration(
            FindIntegrationsGateway finder, IntegrationChecks checks, SaveIntegrationGateway integrations) {
        return new UpdateIntegrationUseCase(finder, checks, integrations);
    }

    @Bean
    FindIntegration findIntegration(FindIntegrationsGateway integrations) {
        return new FindIntegrationUseCase(integrations);
    }

    @Bean
    ListIntegrations listIntegrations(FindProductGateway products, FindIntegrationsGateway integrations) {
        return new ListIntegrationsUseCase(products, integrations);
    }

    @Bean
    DeleteIntegration deleteIntegration(
            FindIntegrationsGateway finder, FindProductGateway products, DeleteIntegrationGateway integrations) {
        return new DeleteIntegrationUseCase(finder, products, integrations);
    }
}
