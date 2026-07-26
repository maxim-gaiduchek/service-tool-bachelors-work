package ust.servicetool.service.root.domain.location.service;

import ust.servicetool.service.root.domain.location.Region;
import ust.servicetool.service.root.domain.location.dto.RegionDto;

import java.util.List;
import java.util.Optional;

public interface RegionService {

    Optional<Region> findById(Long id);

    Region getByIdOrThrow(Long id);

    List<Region> findAll();

    List<Region> findAllByIds(Iterable<Long> ids);

    List<Region> getAllByIdsOrThrow(Iterable<Long> ids);

    Region create(RegionDto regionDto);

    Region update(Long id, RegionDto regionDto);

    void delete(Long id);
}
