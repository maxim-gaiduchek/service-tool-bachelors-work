package ust.servicetool.service.root.domain.customfield.service.impl;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.service.root.domain.customfield.CustomFieldEntityType;
import ust.servicetool.service.root.domain.customfield.service.CustomFieldEntityService;
import ust.servicetool.service.root.domain.customfield.strategy.CustomFieldEntityStrategy;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service("customFieldEntityService")
@RequiredArgsConstructor
public class CustomFieldEntityServiceImpl implements CustomFieldEntityService {

    private final List<CustomFieldEntityStrategy> entityStrategyList;

    private final Map<CustomFieldEntityType, CustomFieldEntityStrategy> entityStrategies =
            new EnumMap<>(CustomFieldEntityType.class);

    @PostConstruct
    private void init() {
        entityStrategyList.forEach(strategy -> entityStrategies.put(strategy.getEntityType(), strategy));
    }

    @Override
    @Transactional(readOnly = true)
    public BaseEntity getByIdOrThrow(CustomFieldEntityType entityType, Long entityId) {
        return entityStrategies.get(entityType).getByIdOrThrow(entityId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean canRead(CustomFieldEntityType entityType, Long entityId) {
        return entityStrategies.get(entityType).canRead(entityId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean canUpdate(CustomFieldEntityType entityType, Long entityId) {
        return entityStrategies.get(entityType).canUpdate(entityId);
    }
}
