package ust.servicetool.service.chats.domain.request.service.impl;

import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.services.domain.request.dto.ServiceRequestCommonDto;
import ust.servicetool.common.services.domain.request.dto.ServiceRequestUsersDto;
import ust.servicetool.service.chats.client.RootClient;
import ust.servicetool.service.chats.domain.request.service.ServiceRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ServiceRequestServiceImpl implements ServiceRequestService {

    private final RootClient rootClient;

    @Override
    public ServiceRequestCommonDto getById(Long id) {
        return rootClient.getServiceRequestById(id);
    }

    @Override
    public List<ServiceRequestCommonDto> getAllByIds(Iterable<Long> ids) {
        return rootClient.getServiceRequestsByIds(ids);
    }

    @Override
    public ServiceRequestUsersDto getAllUsersRelatedToServiceRequest(Long id) {
        return rootClient.getAllUsersRelatedToServiceRequest(id);
    }

    @Override
    public boolean hasAccessToServiceRequest(Long id, Long userId, Set<Role> roles) {
        return rootClient.hasAccessToServiceRequest(id, userId, roles);
    }
}
