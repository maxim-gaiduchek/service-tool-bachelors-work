package ust.servicetool.service.root.domain.user.service;

import ust.servicetool.common.security.domain.Role;
import ust.servicetool.service.root.domain.user.Worker;
import ust.servicetool.service.root.domain.user.dto.CreateWorkerDto;
import ust.servicetool.service.root.domain.user.dto.UpdateWorkerDto;
import ust.servicetool.service.root.domain.user.dto.WorkerSearchResultDto;
import ust.servicetool.service.root.domain.user.filter.WorkerFilter;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface WorkerService {

    Optional<Worker> findById(Long id);

    Worker getByIdOrThrow(Long id);

    WorkerSearchResultDto findAll(WorkerFilter filter);

    List<Worker> findAllByRoleAndRegionIds(Role role, Collection<Long> regionIds);

    Worker create(CreateWorkerDto workerDto);

    Worker update(Long id, UpdateWorkerDto workerDto);

    void delete(Long id);
}
