package com.nuclea.catalog.usecase.system;

public interface UpdateSystem {
    SystemView execute(String product, SystemPatch patch);
}
