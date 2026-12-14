package com.nuclea.catalog.gateway.mongo;

import java.util.Objects;
import org.springframework.data.mongodb.core.query.Update;

final class DocumentChanges {
    private final Update update = new Update();

    DocumentChanges diff(String path, Object before, Object after) {
        if (Objects.equals(before, after)) {
            return this;
        }
        if (after == null) {
            update.unset(path);
            return this;
        }
        update.set(path, after);
        return this;
    }

    Update update() {
        return update;
    }
}
