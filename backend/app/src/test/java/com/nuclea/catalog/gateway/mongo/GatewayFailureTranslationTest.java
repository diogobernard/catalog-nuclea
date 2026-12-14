package com.nuclea.catalog.gateway.mongo;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import com.mongodb.MongoTimeoutException;
import com.nuclea.catalog.model.integration.Integration;
import com.nuclea.catalog.model.integration.IntegrationMode;
import com.nuclea.catalog.model.integration.Permission;
import com.nuclea.catalog.model.search.SearchFilters;
import com.nuclea.catalog.model.system.ProductSystem;
import com.nuclea.catalog.model.system.SystemComponent;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

@ExtendWith(MockitoExtension.class)
class GatewayFailureTranslationTest {
    private static final String ID = "6763a1f0c2b4e91a5d0f1a20";
    private static final DataAccessException FAILURE = new DataAccessResourceFailureException("banco fora");
    private static final ProductSystem EMPTY = new ProductSystem("pcr", List.of());
    private static final ProductSystem WITH_ITEM =
        new ProductSystem("pcr", List.of(new SystemComponent("db-firp-core", null, List.of())));
    private static final Integration INTEGRATION = new Integration(
        ID, "pcr", "connector-cd-plugin", "db-firp-core", IntegrationMode.SYNC, "jdbc", Permission.WRITE, null);

    @Mock
    private MongoOperations mongo;

    private MongoSystemGateway systems;
    private MongoIntegrationGateway integrations;

    @BeforeEach
    void setUp() {
        var failures = new MongoFailureHandler();
        systems = new MongoSystemGateway(mongo, failures);
        integrations = new MongoIntegrationGateway(mongo, failures);
    }

    private static void assertDatabaseFailure(Executable call) {
        var error = assertThrows(DatabaseFailureException.class, call);
        assertSame(FAILURE, error.getCause());
    }

    @Test
    void sistema_traduz_a_falha_ao_inserir() {
        when(mongo.insert(any(SystemDocument.class), eq("systems"))).thenThrow(FAILURE);

        assertDatabaseFailure(() -> systems.insert(EMPTY));
    }

    @Test
    void sistema_traduz_a_falha_ao_atualizar() {
        when(mongo.updateFirst(any(Query.class), any(Update.class), eq(SystemDocument.class), eq("systems")))
            .thenThrow(FAILURE);

        assertDatabaseFailure(() -> systems.update(EMPTY, WITH_ITEM));
    }

    @Test
    void sistema_traduz_a_falha_ao_consultar_por_produto_e_por_componente() {
        when(mongo.findOne(any(Query.class), eq(SystemDocument.class), eq("systems"))).thenThrow(FAILURE);
        when(mongo.find(any(Query.class), eq(SystemDocument.class), eq("systems"))).thenThrow(FAILURE);

        assertDatabaseFailure(() -> systems.findByProduct("pcr"));
        assertDatabaseFailure(() -> systems.findByComponent("db-firp-core"));
    }

    @Test
    void integracao_traduz_a_falha_ao_verificar_inserir_e_atualizar() {
        when(mongo.exists(any(Query.class), eq("integrations"))).thenThrow(FAILURE);
        when(mongo.insert(any(IntegrationDocument.class), eq("integrations"))).thenThrow(FAILURE);
        when(mongo.updateFirst(any(Query.class), any(Update.class), eq(IntegrationDocument.class), eq("integrations")))
            .thenThrow(FAILURE);
        var changed = new Integration(ID, "pcr", "connector-cd-plugin", "db-firp-core", IntegrationMode.ASYNC, "jdbc",
            Permission.WRITE, null);

        assertDatabaseFailure(() -> integrations.exists(INTEGRATION.key()));
        assertDatabaseFailure(() -> integrations.insert(INTEGRATION));
        assertDatabaseFailure(() -> integrations.update(INTEGRATION, changed));
    }

    @Test
    void integracao_traduz_a_falha_ao_consultar_listar_e_excluir() {
        when(mongo.findOne(any(Query.class), eq(IntegrationDocument.class), eq("integrations"))).thenThrow(FAILURE);
        when(mongo.find(any(Query.class), eq(IntegrationDocument.class), eq("integrations"))).thenThrow(FAILURE);
        when(mongo.remove(any(Query.class), eq(IntegrationDocument.class), eq("integrations"))).thenThrow(FAILURE);

        assertDatabaseFailure(() -> integrations.findById(ID));
        assertDatabaseFailure(() -> integrations.findByProduct("pcr"));
        assertDatabaseFailure(() -> integrations.findByProductAndComponent("pcr", "db-firp-core"));
        assertDatabaseFailure(() -> integrations.delete(ID));
    }

    @Test
    void usos_do_componente_traduzem_a_falha() {
        when(mongo.find(any(Query.class), eq(SystemDocument.class), eq("systems"))).thenThrow(FAILURE);
        var usages = new MongoComponentUsagesGateway(mongo, new MongoFailureHandler());

        assertDatabaseFailure(() -> usages.findUsages("db-firp-core"));
    }

    @Test
    void busca_traduz_a_falha_do_driver() {
        var timeout = new MongoTimeoutException("sem resposta");
        when(mongo.getCollection("components")).thenThrow(timeout);
        var search = new MongoSearchCatalogGateway(mongo, new MongoFailureHandler());

        var error = assertThrows(DatabaseFailureException.class,
            () -> search.findCandidates(new SearchFilters(null, null, null, null, false)));

        assertInstanceOf(MongoTimeoutException.class, error.getCause());
    }
}
