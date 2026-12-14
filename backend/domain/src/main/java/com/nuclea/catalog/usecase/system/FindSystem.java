package com.nuclea.catalog.usecase.system;

import java.util.Optional;

public interface FindSystem {
    Optional<SystemView> execute(String product);
}
