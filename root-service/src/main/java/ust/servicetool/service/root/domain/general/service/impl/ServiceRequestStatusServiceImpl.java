package ust.servicetool.service.root.domain.general.service.impl;

import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.domain.lang.LanguageCode;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.service.root.domain.exception.mapper.ErrorParamMapper;
import ust.servicetool.service.root.domain.general.ServiceRequestStatus;
import ust.servicetool.service.root.domain.general.ServiceRequestStatusGroup;
import ust.servicetool.service.root.domain.general.dto.ServiceRequestStatusDto;
import ust.servicetool.service.root.domain.general.exception.code.ServiceRequestStatusExceptionCode;
import ust.servicetool.service.root.domain.general.filter.ServiceRequestStatusFilter;
import ust.servicetool.service.root.domain.general.mapper.ServiceRequestStatusMapper;
import ust.servicetool.service.root.domain.general.repository.ServiceRequestStatusRepository;
import ust.servicetool.service.root.domain.general.service.ServiceRequestStatusService;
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
public class ServiceRequestStatusServiceImpl implements ServiceRequestStatusService {

    private final ServiceRequestStatusRepository serviceRequestStatusRepository;
    private final ServiceRequestStatusMapper serviceRequestStatusMapper;
    private final ErrorParamMapper errorParamMapper;

    @Override
    public Optional<ServiceRequestStatus> findById(Long id) {
        return serviceRequestStatusRepository.findById(id);
    }

    @Override
    public ServiceRequestStatus getByIdOrThrow(Long id) {
        return findById(id)
                .orElseThrow(() -> new EntityNotFoundException(ServiceRequestStatusExceptionCode.STATUS_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(id)));
    }

    @Override
    public ServiceRequestStatus getDefaultStatus() {
        return serviceRequestStatusRepository.getFirstByDefaultFlagTrue();
    }

    @Override
    public ServiceRequestStatus getEmergencyStatus() {
        return serviceRequestStatusRepository.getFirstByEmergencyFlagTrue();
    }

    @Override
    public List<ServiceRequestStatus> findAll() {
        return serviceRequestStatusRepository.findAllByDeletedFalse();
    }

    @Override
    public List<ServiceRequestStatus> findAll(ServiceRequestStatusFilter filter) {
        if (filter == null) {
            return findAll();
        }
        var specification = filter.buildSpecificationWithSort();
        return serviceRequestStatusRepository.findAll(specification);
    }

    @Override
    public List<ServiceRequestStatus> findAllByIds(Iterable<Long> ids) {
        return serviceRequestStatusRepository.findAllById(ids);
    }

    @Override
    public List<ServiceRequestStatus> getAllByIdsOrThrow(Iterable<Long> ids) {
        var entities = findAllByIds(ids);
        var entityIds = entities.stream()
                .map(BaseEntity::getId)
                .collect(Collectors.toSet());
        ids.forEach(id -> {
            if (!entityIds.contains(id)) {
                throw new EntityNotFoundException(ServiceRequestStatusExceptionCode.STATUS_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(id));
            }
        });
        return entities;
    }

    @Override
    @Transactional
    public ServiceRequestStatus create(ServiceRequestStatusDto serviceRequestStatusDto) {
        checkCreationPossibility(serviceRequestStatusDto.getNames());
        var serviceRequestStatus = serviceRequestStatusMapper.toEntity(serviceRequestStatusDto);
        updateDefaultAndEmergencyFlags(serviceRequestStatus);
        serviceRequestStatus.setDeleted(false);
        return serviceRequestStatusRepository.save(serviceRequestStatus);
    }

    @Override
    @Transactional
    public ServiceRequestStatus update(Long id, ServiceRequestStatusDto serviceRequestStatusDto) {
        checkUpdatePossibility(serviceRequestStatusDto.getNames(), id);
        var serviceRequestStatus = getByIdOrThrow(id);
        serviceRequestStatusMapper.update(serviceRequestStatus, serviceRequestStatusDto);
        updateDefaultAndEmergencyFlags(serviceRequestStatus);
        return serviceRequestStatusRepository.save(serviceRequestStatus);
    }

    @Override
    @Transactional
    public ServiceRequestStatus updateDefaultFlag(Long id, boolean defaultFlag) {
        checkDefaultFlagIsTrue(defaultFlag);
        var serviceRequestStatus = getByIdOrThrow(id);
        serviceRequestStatus.setDefaultFlag(true);
        updateDefaultAndEmergencyFlags(serviceRequestStatus);
        return serviceRequestStatusRepository.save(serviceRequestStatus);
    }

    @Override
    @Transactional
    public ServiceRequestStatus updateEmergencyFlag(Long id, boolean emergencyFlag) {
        checkEmergencyFlagIsTrue(emergencyFlag);
        var serviceRequestStatus = getByIdOrThrow(id);
        serviceRequestStatus.setEmergencyFlag(true);
        updateDefaultAndEmergencyFlags(serviceRequestStatus);
        return serviceRequestStatusRepository.save(serviceRequestStatus);
    }

    @Override
    public void delete(Long id) {
        var serviceRequestStatus = getByIdOrThrow(id);
        checkDeletionPossibility(serviceRequestStatus);
        serviceRequestStatus.setDeleted(true);
        serviceRequestStatusRepository.save(serviceRequestStatus);
    }

    private void checkCreationPossibility(Map<LanguageCode, String> names) {
        MapUtils.emptyIfNull(names).entrySet().stream()
                .filter(entry -> serviceRequestStatusRepository.existsByName(entry.getValue(),
                        entry.getKey().name()))
                .findFirst()
                .ifPresent(entry -> {
                    throw new ValidationException(ServiceRequestStatusExceptionCode.STATUS_WITH_NAME_ALREADY_EXISTS,
                            errorParamMapper.mapToParamDto(entry.getValue()),
                            errorParamMapper.mapToParamDto(entry.getKey()));
                });
    }

    private void checkUpdatePossibility(Map<LanguageCode, String> names, Long id) {
        MapUtils.emptyIfNull(names).entrySet().stream()
                .filter(entry -> serviceRequestStatusRepository.existsByNameAndIdNot(
                        entry.getValue(), entry.getKey().name(), id))
                .findFirst()
                .ifPresent(entry -> {
                    throw new ValidationException(ServiceRequestStatusExceptionCode.STATUS_WITH_NAME_ALREADY_EXISTS,
                            errorParamMapper.mapToParamDto(entry.getValue()),
                            errorParamMapper.mapToParamDto(entry.getKey()));
                });
    }

    private void checkDefaultFlagIsTrue(boolean defaultFlag) {
        if (!defaultFlag) {
            throw new ValidationException(ServiceRequestStatusExceptionCode.DEFAULT_FLAG_CANNOT_BE_SET_UP_TO_FALSE);
        }
    }

    private void checkEmergencyFlagIsTrue(boolean emergencyFlag) {
        if (!emergencyFlag) {
            throw new ValidationException(ServiceRequestStatusExceptionCode.DEFAULT_FLAG_CANNOT_BE_SET_UP_TO_FALSE);
        }
    }

    private void checkDeletionPossibility(ServiceRequestStatus serviceRequestStatus) {
        if (serviceRequestStatus.getDefaultFlag() || serviceRequestStatus.getEmergencyFlag()) {
            throw new ValidationException(ServiceRequestStatusExceptionCode.DEFAULT_OR_EMERGENCY_STATUS_CANNOT_BE_DELETED,
                    errorParamMapper.mapToParamDto(serviceRequestStatus));
        }
    }

    private void updateDefaultAndEmergencyFlags(ServiceRequestStatus serviceRequestStatus) {
        if (!serviceRequestStatus.getDefaultFlag() && !serviceRequestStatus.getEmergencyFlag()) {
            return;
        }
        if (!ServiceRequestStatusGroup.PENDING.equals(serviceRequestStatus.getStatusGroup())) {
            throw new ValidationException(ServiceRequestStatusExceptionCode.STATUS_WITH_FLAG_MUST_BE_ONLY_WITH_PENDING_GROUP);
        }
        var serviceRequestStatuses = findAll().stream()
                .filter(status -> !Objects.equals(status.getId(), serviceRequestStatus.getId()))
                .toList();
        if (serviceRequestStatus.getDefaultFlag()) {
            serviceRequestStatuses.forEach(requestStatus -> requestStatus.setDefaultFlag(false));
        }
        if (serviceRequestStatus.getEmergencyFlag()) {
            serviceRequestStatuses.forEach(requestStatus -> requestStatus.setEmergencyFlag(false));
        }
        serviceRequestStatusRepository.saveAll(serviceRequestStatuses);
    }
}
