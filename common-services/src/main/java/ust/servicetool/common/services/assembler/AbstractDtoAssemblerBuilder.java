package ust.servicetool.common.services.assembler;

import org.apache.commons.collections4.CollectionUtils;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

public abstract class AbstractDtoAssemblerBuilder<E, D, R> {

    protected final List<E> entities;
    private final Function<List<D>, R> resultMapper;

    protected AbstractDtoAssemblerBuilder(Collection<E> entities, Function<List<D>, R> resultMapper) {
        this.entities = CollectionUtils.emptyIfNull(entities).stream()
                .filter(Objects::nonNull)
                .toList();
        this.resultMapper = resultMapper;
    }

    public static <D> D firstOrNull(List<D> dtos) {
        return dtos.isEmpty() ? null : dtos.getFirst();
    }

    public R assemble() {
        var dtos = entities.stream()
                .map(this::assembleDto)
                .toList();
        return resultMapper.apply(dtos);
    }

    protected abstract D assembleDto(E entity);

    protected <K, V> V getIfLoaded(Map<K, V> loadedValues, K key, V defaultValue) {
        if (loadedValues == null) {
            return null;
        }
        return loadedValues.getOrDefault(key, defaultValue);
    }
}
