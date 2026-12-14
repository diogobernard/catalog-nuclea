package com.nuclea.catalog.model.component;

import com.nuclea.catalog.exception.VersionNotAvailableException;
import com.nuclea.catalog.model.Texts;
import java.util.List;

public sealed interface StackItem {
    String name();

    StackItem withName(String newName);

    record FixedVersion(String name, String version) implements StackItem {
        public FixedVersion {
            Texts.requireText(name, "O nome da tecnologia");
            Texts.requireText(version, "A versão da tecnologia " + name);
        }

        @Override
        public StackItem withName(String newName) {
            return new FixedVersion(newName, version);
        }
    }

    record AvailableVersions(String name, List<String> versions) implements StackItem {
        public AvailableVersions {
            Texts.requireText(name, "O nome da tecnologia");
            if (versions == null || versions.isEmpty()) {
                throw new IllegalArgumentException("Informe ao menos uma versão disponível de " + name);
            }
            versions.forEach(version -> Texts.requireText(version, "A versão disponível de " + name));
            if (versions.stream().distinct().count() != versions.size()) {
                throw new IllegalArgumentException("As versões disponíveis de " + name + " não podem se repetir");
            }
            versions = List.copyOf(versions);
        }

        @Override
        public StackItem withName(String newName) {
            return new AvailableVersions(newName, versions);
        }

        public void requireAvailable(String component, String chosen) {
            if (!versions.contains(chosen)) {
                throw new VersionNotAvailableException(component, name, chosen, versions);
            }
        }
    }
}
