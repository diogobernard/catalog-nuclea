package com.nuclea.catalog.config;

import com.nuclea.catalog.gateway.DeleteComponentGateway;
import com.nuclea.catalog.gateway.FindComponentUsagesGateway;
import com.nuclea.catalog.gateway.FindComponentsGateway;
import com.nuclea.catalog.gateway.FindSystemGateway;
import com.nuclea.catalog.gateway.SaveComponentGateway;
import com.nuclea.catalog.usecase.component.CreateComponent;
import com.nuclea.catalog.usecase.component.CreateComponentUseCase;
import com.nuclea.catalog.usecase.component.DeleteComponent;
import com.nuclea.catalog.usecase.component.DeleteComponentUseCase;
import com.nuclea.catalog.usecase.component.FindComponent;
import com.nuclea.catalog.usecase.component.FindComponentUsages;
import com.nuclea.catalog.usecase.component.FindComponentUsagesUseCase;
import com.nuclea.catalog.usecase.component.FindComponentUseCase;
import com.nuclea.catalog.usecase.component.ListComponents;
import com.nuclea.catalog.usecase.component.ListComponentsUseCase;
import com.nuclea.catalog.usecase.component.UpdateComponent;
import com.nuclea.catalog.usecase.component.UpdateComponentUseCase;
import com.nuclea.catalog.usecase.validations.ControlledValueResolver;
import com.nuclea.catalog.usecase.validations.SynonymRecorder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
class ComponentConfiguration {
    @Bean
    CreateComponent createComponent(
            FindComponentsGateway finder,
            SaveComponentGateway saver,
            ControlledValueResolver resolver,
            SynonymRecorder synonyms) {
        return new CreateComponentUseCase(finder, saver, resolver, synonyms);
    }

    @Bean
    UpdateComponent updateComponent(
            FindComponentsGateway finder,
            SaveComponentGateway saver,
            FindSystemGateway systems,
            ControlledValueResolver resolver,
            SynonymRecorder synonyms) {
        return new UpdateComponentUseCase(finder, saver, systems, resolver, synonyms);
    }

    @Bean
    DeleteComponent deleteComponent(
            FindComponentsGateway finder, FindComponentUsagesGateway usages, DeleteComponentGateway deleter) {
        return new DeleteComponentUseCase(finder, usages, deleter);
    }

    @Bean
    FindComponent findComponent(FindComponentsGateway components) {
        return new FindComponentUseCase(components);
    }

    @Bean
    ListComponents listComponents(FindComponentsGateway components) {
        return new ListComponentsUseCase(components);
    }

    @Bean
    FindComponentUsages findComponentUsages(FindComponentsGateway finder, FindComponentUsagesGateway usages) {
        return new FindComponentUsagesUseCase(finder, usages);
    }
}
