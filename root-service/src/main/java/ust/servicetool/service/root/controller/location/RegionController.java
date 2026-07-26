package ust.servicetool.service.root.controller.location;

import ust.servicetool.service.root.controller.location.api.RegionApi;
import ust.servicetool.service.root.domain.location.dto.RegionDto;
import ust.servicetool.service.root.domain.location.mapper.RegionMapper;
import ust.servicetool.service.root.domain.location.service.RegionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class RegionController implements RegionApi {

    private final RegionService regionService;
    private final RegionMapper regionMapper;

    @Override
    public RegionDto get(Long id) {
        var region = regionService.getByIdOrThrow(id);
        return regionMapper.toDto(region);
    }

    @Override
    public List<RegionDto> getAll() {
        var regions = regionService.findAll();
        return regionMapper.toDtos(regions);
    }

    @Override
    public RegionDto create(RegionDto regionDto) {
        var region = regionService.create(regionDto);
        return regionMapper.toDto(region);
    }

    @Override
    public RegionDto update(Long id, RegionDto regionDto) {
        var region = regionService.update(id, regionDto);
        return regionMapper.toDto(region);
    }

    @Override
    public void delete(Long id) {
        regionService.delete(id);
    }
}
