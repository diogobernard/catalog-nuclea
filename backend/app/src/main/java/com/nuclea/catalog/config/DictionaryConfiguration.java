package com.nuclea.catalog.config;

import com.nuclea.catalog.gateway.FindDictionaryTermGateway;
import com.nuclea.catalog.gateway.SaveDictionaryTermGateway;
import com.nuclea.catalog.usecase.dictionary.CreateTerm;
import com.nuclea.catalog.usecase.dictionary.CreateTermUseCase;
import com.nuclea.catalog.usecase.dictionary.FindTerm;
import com.nuclea.catalog.usecase.dictionary.FindTermUseCase;
import com.nuclea.catalog.usecase.dictionary.ListTerms;
import com.nuclea.catalog.usecase.dictionary.ListTermsUseCase;
import com.nuclea.catalog.usecase.dictionary.SuggestTerms;
import com.nuclea.catalog.usecase.dictionary.SuggestTermsUseCase;
import com.nuclea.catalog.usecase.validations.ControlledValueResolver;
import com.nuclea.catalog.usecase.validations.SynonymRecorder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
class DictionaryConfiguration {
    @Bean
    ControlledValueResolver controlledValueResolver(FindDictionaryTermGateway terms) {
        return new ControlledValueResolver(terms);
    }

    @Bean
    SynonymRecorder synonymRecorder(SaveDictionaryTermGateway terms) {
        return new SynonymRecorder(terms);
    }

    @Bean
    SuggestTerms suggestTerms(FindDictionaryTermGateway terms) {
        return new SuggestTermsUseCase(terms);
    }

    @Bean
    CreateTerm createTerm(FindDictionaryTermGateway finder, SaveDictionaryTermGateway saver) {
        return new CreateTermUseCase(finder, saver);
    }

    @Bean
    FindTerm findTerm(FindDictionaryTermGateway terms) {
        return new FindTermUseCase(terms);
    }

    @Bean
    ListTerms listTerms(FindDictionaryTermGateway terms) {
        return new ListTermsUseCase(terms);
    }
}
