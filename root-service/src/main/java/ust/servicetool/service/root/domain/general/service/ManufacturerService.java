package ust.servicetool.service.root.domain.general.service;

import ust.servicetool.service.root.domain.general.Manufacturer;
import ust.servicetool.service.root.domain.general.dto.ManufacturerDto;
import ust.servicetool.service.root.domain.general.filter.ManufacturerFilter;

import java.util.List;
import java.util.Optional;

public interface ManufacturerService {

    Optional<Manufacturer> findById(Long id);

    Manufacturer getByIdOrThrow(Long id);

    List<Manufacturer> findAll();

    List<Manufacturer> findAll(ManufacturerFilter filter);

    List<Manufacturer> findAllByIds(Iterable<Long> ids);

    List<Manufacturer> getAllByIdsOrThrow(Iterable<Long> ids);

    Manufacturer create(ManufacturerDto manufacturerDto);

    Manufacturer update(Long id, ManufacturerDto manufacturerDto);

    void delete(Long id);
}
