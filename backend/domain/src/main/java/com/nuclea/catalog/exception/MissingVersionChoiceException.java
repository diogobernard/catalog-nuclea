package com.nuclea.catalog.exception;

import com.nuclea.catalog.model.system.PendingChoice;
import java.util.List;
import java.util.stream.Collectors;

public class MissingVersionChoiceException extends RuntimeException {
    private final transient List<PendingChoice> pending;

    public MissingVersionChoiceException(List<PendingChoice> pending) {
        super(pending.stream().map(MissingVersionChoiceException::sentence).collect(Collectors.joining(" ")));
        this.pending = List.copyOf(pending);
    }

    public List<PendingChoice> pending() {
        return pending;
    }

    private static String sentence(PendingChoice choice) {
        return "Escolha a versão do " + choice.technology() + " para o componente " + choice.component()
            + ". Versões disponíveis: " + String.join(", ", choice.availableVersions()) + ".";
    }
}
