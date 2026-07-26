package ust.servicetool.service.root.domain.user.service.impl;

import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.ValidationException;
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
import ust.servicetool.service.root.domain.user.service.UserService;
import ust.servicetool.service.root.domain.user.service.WorkerService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
        var specification = filter.buildSpecification();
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
        var worker = workerMapper.toEntity(workerDto);
        enrichWithModels(worker, workerDto);
        setupCurrentRole(worker);
        var savedWorker = workerRepository.save(worker);
        createAuthCredentials(savedWorker, workerDto);
        return savedWorker;
    }

    @Override
    @Transactional
    public Worker update(Long id, UpdateWorkerDto workerDto) {
        checkRolesForWorker(workerDto);
        var worker = getByIdOrThrow(id);
        var oldAuthEnabled = worker.getAuthEnabled();
        workerMapper.update(worker, workerDto);
        enrichWithModels(worker, workerDto);
        setupCurrentRole(worker);
        var savedWorker = workerRepository.save(worker);
        updateAuthCredentials(savedWorker, workerDto, oldAuthEnabled);
        return savedWorker;
    }

    private void checkRolesForWorker(CreateWorkerDto workerDto) {
        checkRolesForWorker(workerDto.getRoles());
    }

    private void checkRolesForWorker(UpdateWorkerDto workerDto) {
        checkRolesForWorker(workerDto.getRoles());
    }

    private void checkRolesForWorker(Set<Role> roles) {
        CollectionUtils.emptyIfNull(roles).stream()
                .filter(role -> !Role.WORKER_ROLES.contains(role))
                .findFirst()
                .ifPresent(role -> {
                    throw new ValidationException(WorkerExceptionCode.WORKER_CANNOT_BE_GRANTED_ROLE,
                            errorParamMapper.mapToParamDto(role));
                });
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

    private void createAuthCredentials(Worker worker, CreateWorkerDto workerDto) {
        if (!workerDto.isAuthEnabled()) {
            return;
        }
        userService.createCredentials(worker, true, workerDto.getLogin(), workerDto.getPassword(),
                workerDto.getSendMail(), workerDto.getGeneratePassword());
    }

    private void updateAuthCredentials(Worker worker, UpdateWorkerDto workerDto, Boolean oldAuthEnabled) {
        userService.updateCredentials(worker, oldAuthEnabled, workerDto.isAuthEnabled(), workerDto.getLogin(), workerDto.getPassword(),
                workerDto.getGeneratePassword());
    }
}
