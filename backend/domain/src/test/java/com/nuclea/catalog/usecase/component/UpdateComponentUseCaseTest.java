package com.nuclea.catalog.usecase.component;

import static com.nuclea.catalog.support.Fixtures.APPLICATION;
import static com.nuclea.catalog.support.Fixtures.PRODUCT;
import static com.nuclea.catalog.support.Fixtures.anApplication;
import static com.nuclea.catalog.support.Fixtures.anApplicationWith;
import static com.nuclea.catalog.support.Fixtures.atlante;
import static com.nuclea.catalog.support.Fixtures.chosen;
import static com.nuclea.catalog.support.Fixtures.jboss;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.nuclea.catalog.exception.ChosenVersionInUseException;
import com.nuclea.catalog.exception.ComponentNotFoundException;
import com.nuclea.catalog.gateway.FindSystemGateway;
import com.nuclea.catalog.model.component.CatalogComponent;
import com.nuclea.catalog.model.component.StackItem;
import com.nuclea.catalog.model.system.ProductSystem;
import com.nuclea.catalog.support.FakeComponents;
import com.nuclea.catalog.support.FakeDictionary;
import com.nuclea.catalog.usecase.validations.ControlledValueResolver;
import com.nuclea.catalog.usecase.validations.SynonymRecorder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class UpdateComponentUseCaseTest {
    private final CatalogComponent current = anApplication();
    private final FakeDictionary dictionary = FakeDictionary.withCatalogTerms(new ArrayList<>());
    private final FakeComponents components = FakeComponents.of(current);

    @Test
    void altera_so_a_description() {
        var updated = update(List.of(), "Nova", jboss(), atlante("1", "2", "3"));

        assertEquals(new CatalogComponent(APPLICATION, current.type(), "Nova", current.info()), updated);
        assertArrayEquals(new CatalogComponent[] {current, updated}, components.updates().getFirst());
    }

    @Test
    void stack_completa_com_uma_versao_a_mais_no_atlante_preserva_o_jboss() {
        var updated = update(List.of(), "Conector", jboss(), atlante("1", "2", "3", "4"));

        assertEquals(anApplicationWith(jboss(), atlante("1", "2", "3", "4")).info(), updated.info());
    }

    @Test
    void recusa_stack_sem_uma_versao_escolhida_por_produto() {
        var systems = List.of(new ProductSystem(PRODUCT, List.of(chosen(APPLICATION, "3"))));

        var erro = assertThrows(
            ChosenVersionInUseException.class,
            () -> update(systems, "Conector", jboss(), atlante("1", "2")));

        assertEquals(List.of(PRODUCT), erro.products());
        assertEquals("3", erro.version());
        assertEquals(List.of(), components.updates());
    }

    @Test
    void aceita_tecnologia_a_mais_com_available_versions() {
        var springBoot = new StackItem.AvailableVersions("spring-boot", List.of("3", "4"));

        var updated = update(List.of(), "Conector", jboss(), atlante("1", "2", "3"), springBoot);

        assertEquals(3, updated.info().stack().size());
    }

    @Test
    void aceita_mudar_versao_fixa() {
        var updated = update(List.of(), "Conector", new StackItem.FixedVersion("jboss", "9"), atlante("1", "2", "3"));

        assertEquals(new StackItem.FixedVersion("jboss", "9"), updated.info().stack().getFirst());
    }

    @Test
    void normaliza_valores_alterados_e_nao_grava_quando_o_resultado_e_igual() {
        var result = update(List.of(), "Conector", new StackItem.FixedVersion("JBOSS", "8"), atlante("1", "2", "3"));

        assertEquals(current, result);
        assertEquals(List.of(), components.updates());
    }

    @Test
    void recusa_componente_inexistente() {
        assertThrows(ComponentNotFoundException.class, () -> useCase(List.of()).execute("xyz", component -> component));
    }

    private CatalogComponent update(List<ProductSystem> systems, String description, StackItem... stack) {
        return useCase(systems).execute(APPLICATION, component -> withStack(component, description, stack));
    }

    private UpdateComponentUseCase useCase(List<ProductSystem> systems) {
        return new UpdateComponentUseCase(
            components,
            components,
            new SystemsFake(systems),
            new ControlledValueResolver(dictionary),
            new SynonymRecorder(dictionary));
    }

    private static CatalogComponent withStack(CatalogComponent component, String description, StackItem... stack) {
        var info = anApplicationWith(stack).info();
        return new CatalogComponent(component.name(), component.type(), description, info);
    }

    private record SystemsFake(List<ProductSystem> systems) implements FindSystemGateway {
        @Override
        public Optional<ProductSystem> findByProduct(String product) {
            return systems.stream().filter(system -> system.product().equals(product)).findFirst();
        }

        @Override
        public List<ProductSystem> findByComponent(String component) {
            return systems;
        }
    }
}
