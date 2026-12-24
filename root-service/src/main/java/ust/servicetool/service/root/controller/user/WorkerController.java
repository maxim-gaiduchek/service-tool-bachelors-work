package ust.servicetool.service.root.controller.user;

import ust.servicetool.service.root.controller.user.api.WorkerApi;
import ust.servicetool.service.root.domain.user.dto.CreateWorkerDto;
import ust.servicetool.service.root.domain.user.dto.UpdateWorkerDto;
import ust.servicetool.service.root.domain.user.dto.WorkerDto;
import ust.servicetool.service.root.domain.user.dto.WorkerSearchRequestDto;
import ust.servicetool.service.root.domain.user.dto.WorkerSearchResultDto;
import ust.servicetool.service.root.domain.user.mapper.WorkerMapper;
import ust.servicetool.service.root.domain.user.service.WorkerService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class WorkerController implements WorkerApi {

    private final WorkerService workerService;
    private final WorkerMapper workerMapper;

    @Override
    public WorkerDto get(Long id) {
        var worker = workerService.getByIdOrThrow(id);
        return workerMapper.toDtoWithAuthEnabled(worker); // TODO toDto
    }

    @Override
    public WorkerSearchResultDto search(WorkerSearchRequestDto searchRequestDto) {
        var filter = workerMapper.requestToFilter(searchRequestDto);
        return workerService.findAll(filter);
    }

    @Override
    public WorkerDto create(CreateWorkerDto workerDto) {
        var worker = workerService.create(workerDto);
        return workerMapper.toDtoWithAuthEnabled(worker);
    }

    @Override
    public WorkerDto update(Long id, UpdateWorkerDto workerDto) {
        var worker = workerService.update(id, workerDto);
        return workerMapper.toDtoWithAuthEnabled(worker);
    }

    @Override
    public void delete(Long id) {
        workerService.delete(id);
    }
}
