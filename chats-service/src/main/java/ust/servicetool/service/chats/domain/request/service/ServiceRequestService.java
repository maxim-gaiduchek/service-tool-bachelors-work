package ust.servicetool.service.chats.domain.request.service;

import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.services.domain.request.dto.ServiceRequestCommonDto;
import ust.servicetool.common.services.domain.request.dto.ServiceRequestUsersDto;

import java.util.List;
import java.util.Set;

public interface ServiceRequestService {

    ServiceRequestCommonDto getById(Long id);

    List<ServiceRequestCommonDto> getAllByIds(Iterable<Long> ids);

    ServiceRequestUsersDto getAllUsersRelatedToServiceRequest(Long id);

    boolean hasAccessToServiceRequest(Long id, Long userId, Set<Role> roles);
}
