package ust.servicetool.service.root.controller.general;

import ust.servicetool.service.root.controller.general.api.ManufacturerApi;
import ust.servicetool.service.root.domain.general.dto.ManufacturerDto;
import ust.servicetool.service.root.domain.general.dto.ManufacturerSearchRequestDto;
import ust.servicetool.service.root.domain.general.mapper.ManufacturerMapper;
import ust.servicetool.service.root.domain.general.service.ManufacturerService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ManufacturerController implements ManufacturerApi {

    private final ManufacturerService manufacturerService;
    private final ManufacturerMapper manufacturerMapper;

    @Override
    public ManufacturerDto get(Long id) {
        var manufacturer = manufacturerService.getByIdOrThrow(id);
        return manufacturerMapper.toDto(manufacturer);
    }

    @GetMapping
    public List<ManufacturerDto> findAll(@ModelAttribute ManufacturerSearchRequestDto requestDto) {
        var filter = manufacturerMapper.requestToFilter(requestDto);
        var manufacturers = manufacturerService.findAll(filter);
        return manufacturerMapper.toDtos(manufacturers);
    }

    @Override
    public ManufacturerDto create(ManufacturerDto manufacturerDto) {
        var manufacturer = manufacturerService.create(manufacturerDto);
        return manufacturerMapper.toDto(manufacturer);
    }

    @Override
    public ManufacturerDto update(Long id, ManufacturerDto manufacturerDto) {
        var manufacturer = manufacturerService.update(id, manufacturerDto);
        return manufacturerMapper.toDto(manufacturer);
    }

    @Override
    public void delete(Long id) {
        manufacturerService.delete(id);
    }
}
