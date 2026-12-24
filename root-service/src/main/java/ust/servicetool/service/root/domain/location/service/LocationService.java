package ust.servicetool.service.root.domain.location.service;

import ust.servicetool.service.root.domain.location.Location;
import ust.servicetool.service.root.domain.location.dto.LocationDto;
import ust.servicetool.service.root.domain.location.dto.LocationSearchResultDto;
import ust.servicetool.service.root.domain.location.filter.LocationFilter;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface LocationService {

    Optional<Location> findById(Long id);

    Location getByIdOrThrow(Long id);

    LocationSearchResultDto findAll(LocationFilter filter);

    List<Location> findAllByIds(Iterable<Long> ids);

    List<Location> getAllByIdsOrThrow(Iterable<Long> ids);

    boolean existsByCompanyIdAndRegionIds(Long companyId, Collection<Long> regionIds);

    Location create(LocationDto locationDto);

    Location update(Long id, LocationDto locationDto);

    void delete(Long id);
}
