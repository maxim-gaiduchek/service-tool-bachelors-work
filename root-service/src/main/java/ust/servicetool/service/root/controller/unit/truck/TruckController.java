package ust.servicetool.service.root.controller.unit.truck;

import jakarta.annotation.security.RolesAllowed;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import ust.servicetool.service.root.controller.unit.truck.api.TruckApi;
import ust.servicetool.service.root.domain.unit.truck.assembler.TruckDtoAssembler;
import ust.servicetool.service.root.domain.unit.truck.dto.TruckDto;
import ust.servicetool.service.root.domain.unit.truck.dto.TruckFullInfoDto;
import ust.servicetool.service.root.domain.unit.truck.dto.TruckSearchRequestDto;
import ust.servicetool.service.root.domain.unit.truck.dto.TruckSearchResultDto;
import ust.servicetool.service.root.domain.unit.truck.mapper.TruckMapper;
import ust.servicetool.service.root.domain.unit.truck.service.TruckService;
import ust.servicetool.service.root.domain.unit.truck.validation.group.AttachmentUpdateGroup;

@RestController
@RequiredArgsConstructor
public class TruckController implements TruckApi {

    private final TruckService truckService;
    private final TruckMapper truckMapper;
    private final TruckDtoAssembler truckDtoAssembler;

    @Override
    public TruckFullInfoDto get(Long id) {
        var truck = truckService.getByIdOrThrow(id);
        return truckMapper.toFullInfoDto(truck);
    }

    @Override
    public TruckSearchResultDto search(TruckSearchRequestDto searchRequestDto) {
        var filter = truckMapper.requestToFilter(searchRequestDto);
        var trucks = truckService.findAll(filter);
        return truckDtoAssembler.toSearchResultDto(trucks);
    }

    @Override
    public TruckFullInfoDto create(TruckDto truckDto) {
        var truck = truckService.create(truckDto);
        return truckMapper.toFullInfoDto(truck);
    }

    @Override
    public TruckFullInfoDto update(Long id, TruckDto truckDto) {
        var truck = truckService.update(id, truckDto);
        return truckMapper.toFullInfoDto(truck);
    }

    @PutMapping("/{id}/attachments")
    @RolesAllowed({"ADMIN", "SERVICE_COORDINATOR"})
    @PreAuthorize("@accessService.hasAccessToUnit(#id) and (#truckDto.attachments == null "
                  + "or @accessService.hasAccessToUnits(#truckDto.attachments.![id]))")
    public TruckFullInfoDto connectAttachments(@PathVariable Long id,
                                               @RequestBody @Validated(AttachmentUpdateGroup.class) TruckFullInfoDto truckDto) {
        var truck = truckService.attachAttachments(id, truckDto);
        return truckMapper.toFullInfoDto(truck);
    }

    @Override
    public void delete(Long id) {
        truckService.delete(id);
    }
}
