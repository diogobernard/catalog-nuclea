package com.nuclea.catalog.model.system;

import com.nuclea.catalog.model.Texts;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public record SystemComponent(String component, String version, List<ChosenVersion> stack) {
    public SystemComponent {
        Texts.requireText(component, "O componente");
        version = Texts.blankToNull(version);
        stack = List.copyOf(Objects.requireNonNullElse(stack, List.of()));
        if (stack.stream().map(ChosenVersion::name).distinct().count() != stack.size()) {
            throw new IllegalArgumentException("O componente " + component + " repete a escolha de uma tecnologia");
        }
    }

    public Optional<String> chosen(String technology) {
        return stack.stream()
            .filter(choice -> choice.name().equals(technology))
            .map(ChosenVersion::version)
            .findFirst();
    }

    public SystemComponent keepingChoices(Set<String> technologies) {
        List<ChosenVersion> kept = stack.stream().filter(choice -> technologies.contains(choice.name())).toList();
        return new SystemComponent(component, version, kept);
    }
}
