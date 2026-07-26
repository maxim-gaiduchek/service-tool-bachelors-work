package ust.servicetool.service.root.controller.unit.forklift;

import ust.servicetool.service.root.controller.unit.forklift.api.ForkliftApi;
import ust.servicetool.service.root.domain.unit.forklift.dto.ForkliftDto;
import ust.servicetool.service.root.domain.unit.forklift.dto.ForkliftFullInfoDto;
import ust.servicetool.service.root.domain.unit.forklift.dto.ForkliftSearchRequestDto;
import ust.servicetool.service.root.domain.unit.forklift.dto.ForkliftSearchResultDto;
import ust.servicetool.service.root.domain.unit.forklift.mapper.ForkliftMapper;
import ust.servicetool.service.root.domain.unit.forklift.service.ForkliftService;
import ust.servicetool.service.root.domain.unit.forklift.validation.group.ForkliftComponentUpdateGroup;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ForkliftController implements ForkliftApi {

    private final ForkliftService forkliftService;
    private final ForkliftMapper forkliftMapper;

    @Override
    public ForkliftFullInfoDto get(Long id) {
        var forklift = forkliftService.getByIdOrThrow(id);
        return forkliftMapper.toFullInfoDto(forklift);
    }

    @Override
    public ForkliftSearchResultDto search(ForkliftSearchRequestDto searchRequestDto) {
        var filter = forkliftMapper.requestToFilter(searchRequestDto);
        return forkliftService.findAll(filter);
    }

    @Override
    public ForkliftFullInfoDto create(ForkliftDto forkliftDto) {
        var forklift = forkliftService.create(forkliftDto);
        return forkliftMapper.toFullInfoDto(forklift);
    }

    @Override
    public ForkliftFullInfoDto update(Long id, ForkliftDto forkliftDto) {
        var forklift = forkliftService.update(id, forkliftDto);
        return forkliftMapper.toFullInfoDto(forklift);
    }

    @PutMapping("/{id}/components")
    public ForkliftFullInfoDto connectComponents(@PathVariable Long id,
                                                 @RequestBody @Validated(ForkliftComponentUpdateGroup.class) ForkliftFullInfoDto forkliftDto) {
        var forklift = forkliftService.attachComponents(id, forkliftDto);
        return forkliftMapper.toFullInfoDto(forklift);
    }

    @Override
    public void delete(Long id) {
        forkliftService.delete(id);
    }
}
