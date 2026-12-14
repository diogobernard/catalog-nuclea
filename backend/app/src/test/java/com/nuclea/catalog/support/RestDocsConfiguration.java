package com.nuclea.catalog.support;

import static org.springframework.restdocs.operation.preprocess.Preprocessors.modifyHeaders;
import static org.springframework.restdocs.operation.preprocess.Preprocessors.prettyPrint;

import org.springframework.boot.restdocs.test.autoconfigure.RestDocsMockMvcConfigurationCustomizer;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.restdocs.mockmvc.MockMvcRestDocumentationConfigurer;
import org.springframework.restdocs.operation.preprocess.HeadersModifyingOperationPreprocessor;

@TestConfiguration(proxyBeanMethods = false)
public class RestDocsConfiguration implements RestDocsMockMvcConfigurationCustomizer {
    private static final String[] HEADERS_WITHOUT_DOCUMENTARY_VALUE = {
        "Authorization", "Cookie", "Set-Cookie", "Host", "Content-Length", "Vary", "Cache-Control", "Pragma",
        "Expires", "X-Content-Type-Options", "X-XSS-Protection", "X-Frame-Options",
    };

    @Override
    public void customize(MockMvcRestDocumentationConfigurer configurer) {
        configurer.operationPreprocessors()
            .withRequestDefaults(withoutUndocumentedHeaders(), prettyPrint())
            .withResponseDefaults(withoutUndocumentedHeaders(), prettyPrint());
    }

    private static HeadersModifyingOperationPreprocessor withoutUndocumentedHeaders() {
        HeadersModifyingOperationPreprocessor preprocessor = modifyHeaders();
        for (String header : HEADERS_WITHOUT_DOCUMENTARY_VALUE) {
            preprocessor.remove(header);
        }
        return preprocessor;
    }
}
