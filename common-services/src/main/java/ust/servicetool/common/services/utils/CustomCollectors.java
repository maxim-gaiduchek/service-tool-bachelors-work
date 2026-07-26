package ust.servicetool.common.services.utils;

import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.domain.UuidBaseEntity;
import lombok.experimental.UtilityClass;

import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collector;
import java.util.stream.Collectors;

@UtilityClass
public class CustomCollectors {

    public <T extends BaseEntity> Collector<T, ?, Map<Long, T>> toBaseEntityToIdMap() {
        return Collectors.toMap(BaseEntity::getId, Function.identity());
    }

    public <T extends BaseEntity> Collector<T, ?, Map<Long, T>> toBaseEntityToIdPickingFirstMap() {
        return Collectors.toMap(BaseEntity::getId, Function.identity(), (a, b) -> a);
    }

    public <T extends UuidBaseEntity> Collector<T, ?, Map<UUID, T>> toUuidBaseEntityToIdMap() {
        return Collectors.toMap(UuidBaseEntity::getId, Function.identity());
    }

    public <T extends UuidBaseEntity> Collector<T, ?, Map<UUID, T>> toUuidBaseEntityToIdPickingFirstMap() {
        return Collectors.toMap(UuidBaseEntity::getId, Function.identity(), (a, b) -> a);
    }
}
