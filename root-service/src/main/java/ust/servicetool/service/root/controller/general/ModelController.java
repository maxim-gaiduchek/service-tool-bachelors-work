package ust.servicetool.service.root.controller.general;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;
import ust.servicetool.service.root.controller.general.api.ModelApi;
import ust.servicetool.service.root.domain.general.dto.ModelDto;
import ust.servicetool.service.root.domain.general.dto.ModelSearchRequestDto;
import ust.servicetool.service.root.domain.general.mapper.ModelMapper;
import ust.servicetool.service.root.domain.general.service.ModelService;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ModelController implements ModelApi {

    private final ModelService modelService;
    private final ModelMapper modelMapper;

    @Override
    public ModelDto get(Long id) {
        var model = modelService.getByIdOrThrow(id);
        return modelMapper.toDto(model);
    }

    @Override
    public List<ModelDto> findAll(ModelSearchRequestDto requestDto) {
        var filter = modelMapper.requestToFilter(requestDto);
        var models = modelService.findAll(filter);
        return modelMapper.toDtos(models);
    }

    @Override
    public ModelDto create(ModelDto modelDto) {
        var model = modelService.create(modelDto);
        return modelMapper.toDto(model);
    }

    @Override
    public ModelDto update(Long id, ModelDto modelDto) {
        var model = modelService.update(id, modelDto);
        return modelMapper.toDto(model);
    }

    @Override
    public void delete(Long id) {
        modelService.delete(id);
    }
}
