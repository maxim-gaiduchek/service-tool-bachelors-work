package ust.servicetool.service.root.domain.general.service.impl;

import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.domain.lang.LanguageCode;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.service.root.domain.exception.mapper.ErrorParamMapper;
import ust.servicetool.service.root.domain.general.ServiceRequestType;
import ust.servicetool.service.root.domain.general.dto.ServiceRequestTypeDto;
import ust.servicetool.service.root.domain.general.exception.code.ServiceRequestTypeExceptionCode;
import ust.servicetool.service.root.domain.general.filter.ServiceRequestTypeFilter;
import ust.servicetool.service.root.domain.general.mapper.ServiceRequestTypeMapper;
import ust.servicetool.service.root.domain.general.repository.ServiceRequestTypeRepository;
import ust.servicetool.service.root.domain.general.service.ServiceRequestTypeService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ServiceRequestTypeServiceImpl implements ServiceRequestTypeService {

    private final ServiceRequestTypeRepository serviceRequestTypeRepository;
    private final ServiceRequestTypeMapper serviceRequestTypeMapper;
    private final ErrorParamMapper errorParamMapper;

    @Override
    public Optional<ServiceRequestType> findById(Long id) {
        return serviceRequestTypeRepository.findById(id);
    }

    @Override
    public ServiceRequestType getByIdOrThrow(Long id) {
        return findById(id)
                .orElseThrow(() -> new EntityNotFoundException(ServiceRequestTypeExceptionCode.TYPE_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(id)));
    }

    @Override
    public ServiceRequestType getEmergencyType() {
        return serviceRequestTypeRepository.getFirstByEmergencyFlagTrue();
    }

    @Override
    public List<ServiceRequestType> findAll() {
        return serviceRequestTypeRepository.findAllByDeletedFalse();
    }

    @Override
    public List<ServiceRequestType> findAll(ServiceRequestTypeFilter filter) {
        if (filter == null) {
            return findAll();
        }
        var specification = filter.buildSpecificationWithSort();
        return serviceRequestTypeRepository.findAll(specification);
    }

    @Override
    public List<ServiceRequestType> findAllByIds(Iterable<Long> ids) {
        return serviceRequestTypeRepository.findAllById(ids);
    }

    @Override
    public List<ServiceRequestType> getAllByIdsOrThrow(Iterable<Long> ids) {
        var entities = findAllByIds(ids);
        var entityIds = entities.stream()
                .map(BaseEntity::getId)
                .collect(Collectors.toSet());
        ids.forEach(id -> {
            if (!entityIds.contains(id)) {
                throw new EntityNotFoundException(ServiceRequestTypeExceptionCode.TYPE_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(id));
            }
        });
        return entities;
    }

    @Override
    @Transactional
    public ServiceRequestType create(ServiceRequestTypeDto serviceRequestTypeDto) {
        checkCreationPossibility(serviceRequestTypeDto.getNames());
        var serviceRequestType = serviceRequestTypeMapper.toEntity(serviceRequestTypeDto);
        updateEmergencyFlag(serviceRequestType);
        serviceRequestType.setDeleted(false);
        return serviceRequestTypeRepository.save(serviceRequestType);
    }

    @Override
    @Transactional
    public ServiceRequestType update(Long id, ServiceRequestTypeDto serviceRequestTypeDto) {
        checkUpdatePossibility(serviceRequestTypeDto.getNames(), id);
        var serviceRequestType = getByIdOrThrow(id);
        serviceRequestTypeMapper.update(serviceRequestType, serviceRequestTypeDto);
        updateEmergencyFlag(serviceRequestType);
        return serviceRequestTypeRepository.save(serviceRequestType);
    }

    @Override
    @Transactional
    public ServiceRequestType updateEmergencyFlag(Long id, boolean emergencyFlag) {
        checkEmergencyFlagIsTrue(emergencyFlag);
        var serviceRequestType = getByIdOrThrow(id);
        serviceRequestType.setEmergencyFlag(true);
        updateEmergencyFlag(serviceRequestType);
        return serviceRequestTypeRepository.save(serviceRequestType);
    }

    @Override
    public void delete(Long id) {
        var serviceRequestType = getByIdOrThrow(id);
        checkDeletionPossibility(serviceRequestType);
        serviceRequestType.setDeleted(true);
        serviceRequestTypeRepository.save(serviceRequestType);
    }

    private void checkCreationPossibility(Map<LanguageCode, String> names) {
        MapUtils.emptyIfNull(names).entrySet().stream()
                .filter(entry -> serviceRequestTypeRepository.existsByName(entry.getValue(),
                        entry.getKey().name()))
                .findFirst()
                .ifPresent(entry -> {
                    throw new ValidationException(ServiceRequestTypeExceptionCode.TYPE_WITH_NAME_ALREADY_EXISTS,
                            errorParamMapper.mapToParamDto(entry.getValue()),
                            errorParamMapper.mapToParamDto(entry.getKey()));
                });
    }

    private void checkUpdatePossibility(Map<LanguageCode, String> names, Long id) {
        MapUtils.emptyIfNull(names).entrySet().stream()
                .filter(entry -> serviceRequestTypeRepository.existsByNameAndIdNot(
                        entry.getValue(), entry.getKey().name(), id))
                .findFirst()
                .ifPresent(entry -> {
                    throw new ValidationException(ServiceRequestTypeExceptionCode.TYPE_WITH_NAME_ALREADY_EXISTS,
                            errorParamMapper.mapToParamDto(entry.getValue()),
                            errorParamMapper.mapToParamDto(entry.getKey()));
                });
    }

    private void checkEmergencyFlagIsTrue(boolean emergencyFlag) {
        if (!emergencyFlag) {
            throw new ValidationException(ServiceRequestTypeExceptionCode.EMERGENCY_FLAG_CANNOT_BE_SET_UP_TO_FALSE);
        }
    }

    private void checkDeletionPossibility(ServiceRequestType serviceRequestType) {
        if (serviceRequestType.getEmergencyFlag()) {
            throw new ValidationException(ServiceRequestTypeExceptionCode.EMERGENCY_TYPE_CANNOT_BE_DELETED,
                    errorParamMapper.mapToParamDto(serviceRequestType));
        }
    }

    private void updateEmergencyFlag(ServiceRequestType serviceRequestType) {
        if (!serviceRequestType.getEmergencyFlag()) {
            return;
        }
        var serviceRequestTypes = findAll().stream()
                .filter(type -> !Objects.equals(type.getId(), serviceRequestType.getId()))
                .toList();
        serviceRequestTypes.forEach(requestType -> requestType.setEmergencyFlag(false));
        serviceRequestTypeRepository.saveAll(serviceRequestTypes);
    }
}
