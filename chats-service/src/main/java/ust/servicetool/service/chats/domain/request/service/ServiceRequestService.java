package ust.servicetool.service.chats.domain.request.service;

import ust.servicetool.common.services.domain.request.dto.ServiceRequestCommonDto;
import ust.servicetool.common.services.domain.request.dto.ServiceRequestUsersDto;

import java.util.List;

public interface ServiceRequestService {

    ServiceRequestCommonDto getById(Long id);

    List<ServiceRequestCommonDto> getAllByIds(Iterable<Long> ids);

    ServiceRequestUsersDto getAllUsersRelatedToServiceRequest(Long id);
}
