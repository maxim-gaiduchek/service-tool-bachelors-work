package ust.servicetool.service.root.domain.general.service;

import ust.servicetool.service.root.domain.general.ServiceRequestStatus;
import ust.servicetool.service.root.domain.general.dto.ServiceRequestStatusDto;
import ust.servicetool.service.root.domain.general.filter.ServiceRequestStatusFilter;

import java.util.List;
import java.util.Optional;

public interface ServiceRequestStatusService {

    Optional<ServiceRequestStatus> findById(Long id);

    ServiceRequestStatus getByIdOrThrow(Long id);

    ServiceRequestStatus getDefaultStatus();

    ServiceRequestStatus getEmergencyStatus();

    List<ServiceRequestStatus> findAll();

    List<ServiceRequestStatus> findAll(ServiceRequestStatusFilter filter);

    List<ServiceRequestStatus> findAllByIds(Iterable<Long> ids);

    List<ServiceRequestStatus> getAllByIdsOrThrow(Iterable<Long> ids);

    ServiceRequestStatus create(ServiceRequestStatusDto serviceRequestStatusDto);

    ServiceRequestStatus update(Long id, ServiceRequestStatusDto serviceRequestStatusDto);

    ServiceRequestStatus updateDefaultFlag(Long id, boolean defaultFlag);

    ServiceRequestStatus updateEmergencyFlag(Long id, boolean emergencyFlag);

    void delete(Long id);
}
