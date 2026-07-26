package ust.servicetool.service.root.controller.unit.component;

import ust.servicetool.service.root.controller.unit.component.api.ForkliftComponentApi;
import ust.servicetool.service.root.domain.unit.component.dto.ForkliftComponentDto;
import ust.servicetool.service.root.domain.unit.component.dto.ForkliftComponentSearchRequestDto;
import ust.servicetool.service.root.domain.unit.component.dto.ForkliftComponentSearchResultDto;
import ust.servicetool.service.root.domain.unit.component.mapper.ForkliftComponentMapper;
import ust.servicetool.service.root.domain.unit.component.service.ForkliftComponentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ForkliftComponentController implements ForkliftComponentApi {

    private final ForkliftComponentService forkliftComponentService;
    private final ForkliftComponentMapper forkliftComponentMapper;

    @Override
    public ForkliftComponentDto get(Long id) {
        var forkliftComponent = forkliftComponentService.getByIdOrThrow(id);
        return forkliftComponentMapper.toDto(forkliftComponent);
    }

    @Override
    public ForkliftComponentSearchResultDto search(ForkliftComponentSearchRequestDto searchRequestDto) {
        var filter = forkliftComponentMapper.requestToFilter(searchRequestDto);
        return forkliftComponentService.findAll(filter);
    }

    @Override
    public ForkliftComponentDto create(ForkliftComponentDto forkliftComponentDto) {
        var forkliftComponent = forkliftComponentService.create(forkliftComponentDto);
        return forkliftComponentMapper.toDto(forkliftComponent);
    }

    @Override
    public ForkliftComponentDto update(Long id, ForkliftComponentDto forkliftComponentDto) {
        var forkliftComponent = forkliftComponentService.update(id, forkliftComponentDto);
        return forkliftComponentMapper.toDto(forkliftComponent);
    }

    @Override
    public void delete(Long id) {
        forkliftComponentService.delete(id);
    }
}
