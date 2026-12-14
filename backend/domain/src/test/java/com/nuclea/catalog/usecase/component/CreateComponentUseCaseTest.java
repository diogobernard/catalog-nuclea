package com.nuclea.catalog.usecase.component;

import static com.nuclea.catalog.support.Fixtures.aDatabase;
import static com.nuclea.catalog.support.Fixtures.anApplication;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.nuclea.catalog.exception.ComponentNameInUseException;
import com.nuclea.catalog.exception.UnknownDictionaryTermException;
import com.nuclea.catalog.model.component.CatalogComponent;
import com.nuclea.catalog.model.component.ComponentKind;
import com.nuclea.catalog.model.component.ResourceInfo;
import com.nuclea.catalog.model.component.ComponentType;
import com.nuclea.catalog.support.FakeComponents;
import com.nuclea.catalog.support.FakeDictionary;
import com.nuclea.catalog.usecase.validations.ControlledValueResolver;
import com.nuclea.catalog.usecase.validations.SynonymRecorder;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class CreateComponentUseCaseTest {
    private final List<String> events = new ArrayList<>();
    private final FakeDictionary dictionary = FakeDictionary.withCatalogTerms(events);
    private final FakeComponents components = new FakeComponents(events);
    private final CreateComponentUseCase useCase = new CreateComponentUseCase(
        components, components, new ControlledValueResolver(dictionary), new SynonymRecorder(dictionary));

    @Test
    void grava_o_componente_com_valores_controlados_resolvidos_e_registra_o_sinonimo_depois() {
        var typed = new CatalogComponent(
            "db-firp-core", ComponentType.DATABASE, null, new ResourceInfo("POSTGRES", ComponentKind.RELATIONAL, "16"));

        var saved = useCase.execute(typed);

        assertEquals(aDatabase(), saved);
        assertEquals(List.of("componente:db-firp-core", "sinonimo:technology:postgres:POSTGRES"), events);
    }

    @Test
    void grava_aplicacao_sem_sinonimo_quando_os_valores_ja_sao_as_chaves() {
        var saved = useCase.execute(anApplication());

        assertEquals(anApplication(), saved);
        assertEquals(List.of("componente:connector-cd-plugin"), events);
    }

    @Test
    void recusa_nome_em_uso_sem_gravar() {
        var repeated = new FakeComponents(events, aDatabase());
        var repeatedUseCase = new CreateComponentUseCase(
            repeated, repeated, new ControlledValueResolver(dictionary), new SynonymRecorder(dictionary));

        assertThrows(ComponentNameInUseException.class, () -> repeatedUseCase.execute(aDatabase()));

        assertEquals(List.of(aDatabase()), repeated.components());
    }

    @Test
    void recusa_tecnologia_sem_termo_sem_gravar() {
        var unknown = new CatalogComponent(
            "db-x", ComponentType.DATABASE, null, new ResourceInfo("postgis", ComponentKind.RELATIONAL, "1"));

        assertThrows(UnknownDictionaryTermException.class, () -> useCase.execute(unknown));

        assertEquals(List.of(), components.components());
    }
}
