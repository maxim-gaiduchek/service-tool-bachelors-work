package ust.servicetool.service.root.domain.unit.component.service;

import ust.servicetool.service.root.domain.unit.component.ForkliftComponent;
import ust.servicetool.service.root.domain.unit.component.dto.ForkliftComponentDto;
import ust.servicetool.service.root.domain.unit.component.dto.ForkliftComponentSearchResultDto;
import ust.servicetool.service.root.domain.unit.component.filter.ForkliftComponentFilter;

import java.util.List;
import java.util.Optional;

public interface ForkliftComponentService {

    Optional<ForkliftComponent> findById(Long id);

    ForkliftComponent getByIdOrThrow(Long id);

    ForkliftComponentSearchResultDto findAll(ForkliftComponentFilter filter);

    List<ForkliftComponent> findAllByIds(Iterable<Long> ids);

    List<ForkliftComponent> getAllByIdsOrThrow(Iterable<Long> ids);

    ForkliftComponent create(ForkliftComponentDto forkliftDto);

    ForkliftComponent update(Long id, ForkliftComponentDto forkliftDto);

    void delete(Long id);
}
