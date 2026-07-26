package ust.servicetool.service.root.domain.unit.forklift.service;

import ust.servicetool.service.root.domain.unit.forklift.Forklift;
import ust.servicetool.service.root.domain.unit.forklift.dto.ForkliftDto;
import ust.servicetool.service.root.domain.unit.forklift.dto.ForkliftFullInfoDto;
import ust.servicetool.service.root.domain.unit.forklift.dto.ForkliftSearchResultDto;
import ust.servicetool.service.root.domain.unit.forklift.filter.ForkliftFilter;

import java.util.List;
import java.util.Optional;

public interface ForkliftService {

    Optional<Forklift> findById(Long id);

    Forklift getByIdOrThrow(Long id);

    ForkliftSearchResultDto findAll(ForkliftFilter filter);

    List<Forklift> findAllByIds(Iterable<Long> ids);

    List<Forklift> getAllByIdsOrThrow(Iterable<Long> ids);

    Forklift create(ForkliftDto forkliftDto);

    Forklift update(Long id, ForkliftDto forkliftDto);

    Forklift attachComponents(Long id, ForkliftFullInfoDto forkliftDto);

    void delete(Long id);
}
