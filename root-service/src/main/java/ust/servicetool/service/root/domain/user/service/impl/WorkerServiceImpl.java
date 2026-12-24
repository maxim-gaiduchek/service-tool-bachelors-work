package ust.servicetool.service.root.domain.user.service.impl;

import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.security.domain.user.dto.UserCredentialsDto;
import ust.servicetool.common.security.service.AccessService;
import ust.servicetool.common.services.exception.AccessException;
import ust.servicetool.common.services.exception.code.AccessExceptionCode;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.service.root.domain.customfield.CustomFieldEntityType;
import ust.servicetool.service.root.domain.customfield.service.CustomFieldUpdateService;
import ust.servicetool.service.root.domain.exception.mapper.ErrorParamMapper;
import ust.servicetool.service.root.domain.location.dto.RegionDto;
import ust.servicetool.service.root.domain.location.service.RegionService;
import ust.servicetool.service.root.domain.user.Worker;
import ust.servicetool.service.root.domain.user.dto.CreateWorkerDto;
import ust.servicetool.service.root.domain.user.dto.UpdateWorkerDto;
import ust.servicetool.service.root.domain.user.dto.WorkerSearchResultDto;
import ust.servicetool.service.root.domain.user.exception.code.WorkerExceptionCode;
import ust.servicetool.service.root.domain.user.filter.WorkerFilter;
import ust.servicetool.service.root.domain.user.mapper.WorkerMapper;
import ust.servicetool.service.root.domain.user.repository.WorkerRepository;
import ust.servicetool.service.root.domain.user.service.UserHistoryService;
import ust.servicetool.service.root.domain.user.service.UserService;
import ust.servicetool.service.root.domain.user.service.WorkerService;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WorkerServiceImpl implements WorkerService {

    private final WorkerRepository workerRepository;
    private final WorkerMapper workerMapper;
    private final RegionService regionService;
    private final ErrorParamMapper errorParamMapper;
    private final UserService userService;
    private final UserHistoryService userHistoryService;
    private final AccessService commonAccessService;
    private final CustomFieldUpdateService customFieldUpdateService;

    @Override
    public Optional<Worker> findById(Long id) {
        return workerRepository.findById(id);
    }

    @Override
    public Worker getByIdOrThrow(Long id) {
        return findById(id)
                .orElseThrow(() -> new EntityNotFoundException(WorkerExceptionCode.WORKER_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(id)));
    }

    @Override
    public WorkerSearchResultDto findAll(WorkerFilter filter) {
        var specification = filter.buildSpecificationWithSort();
        var pageable = filter.buildPageable();
        var page = workerRepository.findAll(specification, pageable);
        return workerMapper.toSearchResultDto(page, pageable.getPageNumber() + 1, page.getTotalPages(),
                page.getTotalElements());
    }

    @Override
    public List<Worker> findAllByRoleAndRegionIds(Role role, Collection<Long> regionIds) {
        return workerRepository.findAllByRolesContainsAndRegionsIdIn(role, regionIds);
    }

    @Override
    @Transactional
    public Worker create(CreateWorkerDto workerDto) {
        checkRolesForWorker(workerDto);
        checkAdminRoleIsGrantedByAdmin(workerDto.getRoles());
        var credentialsDto = workerDto.getCredentials();
        var authEnabled = fetchAuthEnabled(credentialsDto);
        var worker = workerMapper.toEntity(workerDto, authEnabled); // TODO save auth enabled there?
        enrichWithModels(worker, workerDto);
        setupCurrentRole(worker);
        var savedWorker = workerRepository.save(worker);
        userHistoryService.createHistoryForNewUser(savedWorker);
        customFieldUpdateService.updateIfSpecified(CustomFieldEntityType.USER, savedWorker,
                workerDto.getCustomFields());
        workerRepository.flush();
        userService.createCredentials(savedWorker, credentialsDto);
        return savedWorker;
    }

    @Override
    @Transactional
    public Worker update(Long id, UpdateWorkerDto workerDto) {
        checkRolesForWorker(workerDto);
        checkAdminRoleIsGrantedByAdmin(workerDto.getRoles());
        var worker = getByIdOrThrow(id);
        checkAdminIsManagedByAdmin(worker);
        userService.checkIsNotDeleted(worker);
        userService.checkEmailCanBeChanged(worker, workerDto.getEmail());
        var credentialsDto = workerDto.getCredentials();
        var oldAuthEnabled = worker.getAuthEnabled();
        var authEnabled = fetchAuthEnabled(credentialsDto, oldAuthEnabled);
        var oldWorkerHistoryDto = userHistoryService.toHistoryDto(worker);
        customFieldUpdateService.updateIfSpecified(CustomFieldEntityType.USER, worker, workerDto.getCustomFields());
        workerMapper.update(worker, workerDto, authEnabled); // TODO save auth enabled there?
        enrichWithModels(worker, workerDto);
        setupCurrentRole(worker);
        var savedWorker = workerRepository.save(worker);
        userHistoryService.createHistoryForUpdatedUser(oldWorkerHistoryDto, savedWorker);
        workerRepository.flush();
        userService.updateCredentials(savedWorker, credentialsDto, oldAuthEnabled);
        userService.publishUserUpdate(savedWorker);
        return savedWorker;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        var worker = getByIdOrThrow(id);
        checkAdminIsManagedByAdmin(worker);
        var oldWorkerHistoryDto = userHistoryService.toHistoryDto(worker);
        userService.delete(worker);
        userHistoryService.createHistoryForDeletedUser(oldWorkerHistoryDto, worker);
    }

    private void checkRolesForWorker(CreateWorkerDto workerDto) {
        checkRolesForWorker(workerDto.getRoles());
    }

    private void checkRolesForWorker(UpdateWorkerDto workerDto) {
        checkRolesForWorker(workerDto.getRoles());
    }

    private void checkRolesForWorker(Set<Role> roles) {
        if (CollectionUtils.isEmpty(roles)) {
            throw new ValidationException(WorkerExceptionCode.WORKER_HAS_NOT_GOT_ANY_ROLES);
        }
        CollectionUtils.emptyIfNull(roles).stream()
                .filter(role -> !Role.WORKER_ROLES.contains(role))
                .findFirst()
                .ifPresent(role -> {
                    throw new ValidationException(WorkerExceptionCode.WORKER_CANNOT_BE_GRANTED_ROLE,
                            errorParamMapper.mapToParamDto(role));
                });
    }

    private void checkAdminRoleIsGrantedByAdmin(Set<Role> roles) {
        if (CollectionUtils.emptyIfNull(roles).contains(Role.ROLE_ADMIN)) {
            checkCurrentUserIsAdmin();
        }
    }

    private void checkAdminIsManagedByAdmin(Worker worker) {
        if (CollectionUtils.emptyIfNull(worker.getRoles()).contains(Role.ROLE_ADMIN)) {
            checkCurrentUserIsAdmin();
        }
    }

    private void checkCurrentUserIsAdmin() {
        if (!commonAccessService.hasAnyRole(Role.ROLE_ADMIN)) {
            throw new AccessException(AccessExceptionCode.ACCESS_DENIED);
        }
    }

    private boolean fetchAuthEnabled(UserCredentialsDto credentialsDto) {
        return fetchAuthEnabled(credentialsDto, false);
    }

    private boolean fetchAuthEnabled(UserCredentialsDto credentialsDto, Boolean currentAuthEnabled) {
        return Optional.ofNullable(credentialsDto)
                .map(UserCredentialsDto::getAuthEnabled)
                .orElse(Boolean.TRUE.equals(currentAuthEnabled));
    }

    private void enrichWithModels(Worker worker, CreateWorkerDto workerDto) {
        enrichWithModels(worker, workerDto.getRegions());
    }

    private void enrichWithModels(Worker worker, UpdateWorkerDto workerDto) {
        enrichWithModels(worker, workerDto.getRegions());
    }

    private void enrichWithModels(Worker worker, List<RegionDto> regionDtos) {
        var regionIds = CollectionUtils.emptyIfNull(regionDtos).stream()
                .map(RegionDto::getId)
                .collect(Collectors.toSet());
        var regions = regionService.getAllByIdsOrThrow(regionIds);
        worker.setRegions(regions);
    }

    private void setupCurrentRole(Worker worker) {
        var roles = worker.getRoles();
        var currentRole = worker.getCurrentRole();
        if (currentRole != null && roles.contains(currentRole)) {
            return;
        }
        worker.getRoles().stream()
                .min(Comparator.comparingInt(Enum::ordinal))
                .ifPresent(worker::setCurrentRole);
    }
}
