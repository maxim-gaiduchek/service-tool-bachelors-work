package ust.servicetool.service.root.domain.general.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.security.service.AccessService;
import ust.servicetool.common.services.exception.AccessException;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.common.services.exception.code.AccessExceptionCode;
import ust.servicetool.service.root.domain.exception.mapper.ErrorParamMapper;
import ust.servicetool.service.root.domain.general.Manufacturer;
import ust.servicetool.service.root.domain.general.Model;
import ust.servicetool.service.root.domain.general.dto.ModelDto;
import ust.servicetool.service.root.domain.general.exception.code.ModelExceptionCode;
import ust.servicetool.service.root.domain.general.filter.ModelFilter;
import ust.servicetool.service.root.domain.general.mapper.ModelMapper;
import ust.servicetool.service.root.domain.general.repository.ModelRepository;
import ust.servicetool.service.root.domain.general.service.ManufacturerService;
import ust.servicetool.service.root.domain.general.service.ModelService;
import ust.servicetool.service.root.domain.unit.UnitType;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ModelServiceImpl implements ModelService {

    private final ModelRepository modelRepository;
    private final ModelMapper modelMapper;
    private final ManufacturerService manufacturerService;
    private final ErrorParamMapper errorParamMapper;
    private final AccessService commonAccessService;

    @Override
    public Optional<Model> findById(Long id) {
        return modelRepository.findById(id);
    }

    @Override
    public Model getByIdOrThrow(Long id) {
        return findById(id)
                .orElseThrow(() -> new EntityNotFoundException(ModelExceptionCode.MODEL_DOES_NOT_EXIST,
                        errorParamMapper.mapToParamDto(id)));
    }

    @Override
    public Model getForUnitTypeOrThrow(Long id, UnitType unitType) {
        var model = getByIdOrThrow(id);
        checkIsForUnitType(model, unitType);
        return model;
    }

    @Override
    @Transactional
    public Model getOrCreateForUnitType(ModelDto modelDto, UnitType unitType) {
        if (modelDto.getId() != null) {
            return getForUnitTypeOrThrow(modelDto.getId(), unitType);
        }
        checkCurrentUserCanCreateModels();
        var model = buildNewModel(modelDto);
        checkIsForUnitType(model, unitType);
        return modelRepository.save(model);
    }

    @Override
    public List<Model> findAll() {
        return modelRepository.findAllByDeletedFalse();
    }

    @Override
    public List<Model> findAll(ModelFilter filter) {
        if (filter == null) {
            return findAll();
        }
        return modelRepository.findAll(filter.buildSpecificationWithSort());
    }

    @Override
    @Transactional
    public Model create(ModelDto modelDto) {
        return modelRepository.save(buildNewModel(modelDto));
    }

    @Override
    @Transactional
    public Model update(Long id, ModelDto modelDto) {
        var model = getByIdOrThrow(id);
        var manufacturer = manufacturerService.getByIdOrThrow(modelDto.getManufacturer().getId());
        if (modelRepository.existsByNameIgnoreCaseAndManufacturerIdAndIdNot(modelDto.getName(), manufacturer.getId(),
                id)) {
            throw nameAlreadyExists(modelDto.getName(), manufacturer);
        }
        if (manufacturer.getUnitType() != model.getManufacturer().getUnitType()) {
            throw new ValidationException(ModelExceptionCode.MODEL_MANUFACTURER_UNIT_TYPE_CANNOT_BE_CHANGED,
                    errorParamMapper.mapToParamDto(model),
                    errorParamMapper.mapToParamDto(manufacturer));
        }
        modelMapper.update(model, modelDto);
        model.setManufacturer(manufacturer);
        return modelRepository.save(model);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        var model = getByIdOrThrow(id);
        model.setDeleted(true);
        modelRepository.save(model);
    }

    private Model buildNewModel(ModelDto modelDto) {
        var manufacturer = manufacturerService.getByIdOrThrow(modelDto.getManufacturer().getId());
        if (modelRepository.existsByNameIgnoreCaseAndManufacturerId(modelDto.getName(), manufacturer.getId())) {
            throw nameAlreadyExists(modelDto.getName(), manufacturer);
        }
        var model = modelMapper.toEntity(modelDto);
        model.setManufacturer(manufacturer);
        model.setDeleted(false);
        return model;
    }

    private void checkCurrentUserCanCreateModels() {
        if (!commonAccessService.hasAnyRole(Role.ROLE_ADMIN)) {
            throw new AccessException(AccessExceptionCode.ACCESS_DENIED);
        }
    }

    private void checkIsForUnitType(Model model, UnitType unitType) {
        if (model.getManufacturer().getUnitType() != unitType) {
            throw new ValidationException(ModelExceptionCode.MODEL_IS_NOT_FOR_UNIT_TYPE,
                    errorParamMapper.mapToParamDto(model),
                    errorParamMapper.mapToParamDto(unitType));
        }
    }

    private ValidationException nameAlreadyExists(String name, Manufacturer manufacturer) {
        return new ValidationException(ModelExceptionCode.MODEL_WITH_NAME_ALREADY_EXISTS,
                errorParamMapper.mapToParamDto(name),
                errorParamMapper.mapToParamDto(manufacturer));
    }
}
