package ust.servicetool.service.root.domain.general.service;

import ust.servicetool.service.root.domain.general.ServiceRequestType;
import ust.servicetool.service.root.domain.general.dto.ServiceRequestTypeDto;
import ust.servicetool.service.root.domain.general.filter.ServiceRequestTypeFilter;

import java.util.List;
import java.util.Optional;

public interface ServiceRequestTypeService {

    Optional<ServiceRequestType> findById(Long id);

    ServiceRequestType getByIdOrThrow(Long id);

    ServiceRequestType getEmergencyType();

    List<ServiceRequestType> findAll();

    List<ServiceRequestType> findAll(ServiceRequestTypeFilter filter);

    List<ServiceRequestType> findAllByIds(Iterable<Long> ids);

    List<ServiceRequestType> getAllByIdsOrThrow(Iterable<Long> ids);

    ServiceRequestType create(ServiceRequestTypeDto serviceRequestTypeDto);

    ServiceRequestType update(Long id, ServiceRequestTypeDto serviceRequestTypeDto);

    ServiceRequestType updateEmergencyFlag(Long id, boolean emergencyFlag);

    void delete(Long id);
}
