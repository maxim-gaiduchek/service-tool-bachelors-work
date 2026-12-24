package ust.servicetool.service.root.domain.general.service;

import ust.servicetool.service.root.domain.general.Model;
import ust.servicetool.service.root.domain.general.dto.ModelDto;
import ust.servicetool.service.root.domain.general.filter.ModelFilter;
import ust.servicetool.service.root.domain.unit.UnitType;

import java.util.List;
import java.util.Optional;

public interface ModelService {

    Optional<Model> findById(Long id);

    Model getByIdOrThrow(Long id);

    Model getForUnitTypeOrThrow(Long id, UnitType unitType);

    Model getOrCreateForUnitType(ModelDto modelDto, UnitType unitType);

    List<Model> findAll();

    List<Model> findAll(ModelFilter filter);

    Model create(ModelDto modelDto);

    Model update(Long id, ModelDto modelDto);

    void delete(Long id);
}
