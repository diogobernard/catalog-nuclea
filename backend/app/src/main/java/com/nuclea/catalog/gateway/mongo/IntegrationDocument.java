package com.nuclea.catalog.gateway.mongo;

import com.nuclea.catalog.model.component.IntegrationRef;
import com.nuclea.catalog.model.integration.Integration;
import com.nuclea.catalog.model.integration.IntegrationMode;
import com.nuclea.catalog.model.integration.Permission;
import java.util.Objects;
import java.util.Optional;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.query.Update;

@Document("integrations")
record IntegrationDocument(
        @Id ObjectId id,
        String product,
        @Field("origin_id") String originId,
        @Field("destination_id") String destinationId,
        String mode,
        String protocol,
        String permission,
        String description) {

    static IntegrationDocument fromDomain(Integration integration) {
        ObjectId id = integration.id() == null ? new ObjectId() : new ObjectId(integration.id());
        return new IntegrationDocument(
            id,
            integration.product(),
            integration.originId(),
            integration.destinationId(),
            integration.mode().value(),
            integration.protocol(),
            permissionOf(integration),
            integration.description());
    }

    Integration toDomain() {
        Permission parsed = permission == null ? null : Permission.fromValue(permission);
        return new Integration(
            id.toHexString(), product, originId, destinationId, IntegrationMode.fromValue(mode), protocol, parsed,
            description);
    }

    IntegrationRef toRef() {
        return new IntegrationRef(id.toHexString(), product, originId, destinationId);
    }

    static Update changes(Integration previous, Integration updated) {
        Update update = new Update();
        change(update, "origin_id", previous.originId(), updated.originId());
        change(update, "destination_id", previous.destinationId(), updated.destinationId());
        change(update, "mode", previous.mode().value(), updated.mode().value());
        change(update, "protocol", previous.protocol(), updated.protocol());
        change(update, "permission", permissionOf(previous), permissionOf(updated));
        change(update, "description", previous.description(), updated.description());
        return update;
    }

    private static void change(Update update, String field, String before, String after) {
        if (Objects.equals(before, after)) {
            return;
        }
        if (after == null) {
            update.unset(field);
            return;
        }
        update.set(field, after);
    }

    private static String permissionOf(Integration integration) {
        return Optional.ofNullable(integration.permission()).map(Permission::value).orElse(null);
    }
}
