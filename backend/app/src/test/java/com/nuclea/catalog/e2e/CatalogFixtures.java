package com.nuclea.catalog.e2e;

import static org.junit.jupiter.api.Assertions.assertEquals;

public final class CatalogFixtures {
    private static final String PRODUCT_JSON = """
        {"name": "%s", "label": "Produto %s", "segmentation": "Pagamentos", "sub_segmentation": "cartoes"}""";
    private static final String CONNECTOR_JSON = """
        {"name": "%s", "type": "application", "description": "Conector de crédito e débito",
         "info": {"language": {"name": "java", "version": "8"},
                  "stack": [{"name": "jboss", "version": "8"},
                            {"name": "atlante", "available_versions": ["1", "2", "3"]}]}}""";
    private static final String DATABASE_JSON = """
        {"name": "%s", "type": "database", "description": "Base transacional",
         "info": {"technology": "postgres", "kind": "relational", "version": "16"}}""";
    private static final String QUEUE_JSON = """
        {"name": "%s", "type": "messaging", "info": {"technology": "rabbitmq", "kind": "queue", "version": "3"}}""";
    private static final String PERSON_JSON = """
        {"name": "%s", "type": "external", "description": "Portador do cartão", "info": {"kind": "person"}}""";
    private static final String INTEGRATION_JSON = """
        {"product": "%s", "origin_id": "%s", "destination_id": "%s", "mode": "%s", "protocol": "%s",%s
         "description": "%s"}""";
    private static final String SYSTEM_JSON = "{\"product\": \"%s\", \"components\": [%s]}";

    private final ApiClient api;

    public CatalogFixtures(ApiClient api) {
        this.api = api;
    }

    public void registerTerms() {
        term("segmentation", "Pagamentos", "pagamentos");
        term("sub-segmentation", "Cartões", "cartoes");
        term("language", "Java", "java");
        term("framework", "JBoss", "jboss");
        term("framework", "Atlante", "atlante");
        term("technology", "PostgreSQL", "postgres");
        term("technology", "RabbitMQ", "rabbitmq");
        term("protocol", "JDBC", "jdbc");
        term("protocol", "HTTPS", "https");
        term("protocol", "AMQP", "amqp");
    }

    public ApiResponse term(String category, String label, String key) {
        String body = "{\"category\": \"%s\", \"label\": \"%s\", \"key\": \"%s\"}".formatted(category, label, key);
        return api.post("/dictionary/terms", body);
    }

    public String product(String name) {
        assertEquals(201, api.post("/products", PRODUCT_JSON.formatted(name, name)).status());
        return name;
    }

    public String connector(String name) {
        return component(CONNECTOR_JSON.formatted(name), name);
    }

    public String database(String name) {
        return component(DATABASE_JSON.formatted(name), name);
    }

    public String queue(String name) {
        return component(QUEUE_JSON.formatted(name), name);
    }

    public String person(String name) {
        return component(PERSON_JSON.formatted(name), name);
    }

    public ApiResponse system(String product, String... components) {
        return api.post("/systems", SYSTEM_JSON.formatted(product, String.join(",", components)));
    }

    public String createdSystem(String product, String... components) {
        assertEquals(201, system(product, components).status());
        return product;
    }

    public static String chosen(String component, String version, String atlante) {
        String stack = "\"stack\": [{\"name\": \"atlante\", \"version\": \"%s\"}]".formatted(atlante);
        return "{\"component\": \"%s\", \"version\": \"%s\", %s}".formatted(component, version, stack);
    }

    public static String plain(String component) {
        return "{\"component\": \"%s\"}".formatted(component);
    }

    public record Link(String product, String origin, String destination) {
    }

    public ApiResponse integration(Link link) {
        return postIntegration(link, "https", "");
    }

    public ApiResponse databaseIntegration(Link link, String permission) {
        String field = permission == null ? "" : " \"permission\": \"%s\",".formatted(permission);
        return postIntegration(link, "jdbc", field);
    }

    public String createdIntegration(Link link) {
        ApiResponse response = integration(link);
        assertEquals(201, response.status());
        return response.text("/id");
    }

    public String createdDatabaseIntegration(Link link) {
        ApiResponse response = databaseIntegration(link, "write");
        assertEquals(201, response.status());
        return response.text("/id");
    }

    private ApiResponse postIntegration(Link link, String protocol, String permissionField) {
        String body = INTEGRATION_JSON.formatted(
            link.product(), link.origin(), link.destination(), "sync", protocol, permissionField, "Chamada");
        return api.post("/integrations", body);
    }

    private String component(String body, String name) {
        assertEquals(201, api.post("/components", body).status());
        return name;
    }
}
