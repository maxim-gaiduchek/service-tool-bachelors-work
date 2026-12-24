package ust.servicetool.service.chats.client;

import ust.servicetool.common.security.configuration.feign.InternalFeignConfiguration;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.services.domain.request.dto.ServiceRequestCommonDto;
import ust.servicetool.common.services.domain.request.dto.ServiceRequestUsersDto;
import ust.servicetool.common.services.domain.user.dto.UserBaseInfoCommonDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Set;

@FeignClient(url = "${feign.root.url}", name = "root-service", configuration = InternalFeignConfiguration.class)
public interface RootClient {

    @GetMapping("/users/internal/{id}")
    UserBaseInfoCommonDto getUserById(@PathVariable Long id);

    @GetMapping("/users/internal")
    List<UserBaseInfoCommonDto> getUsersByIds(@RequestParam Iterable<Long> ids);

    @GetMapping("/service-requests/internal/{id}")
    ServiceRequestCommonDto getServiceRequestById(@PathVariable Long id);

    @GetMapping("/service-requests/internal")
    List<ServiceRequestCommonDto> getServiceRequestsByIds(@RequestParam Iterable<Long> ids);

    @GetMapping("/service-requests/internal/{id}/users")
    ServiceRequestUsersDto getAllUsersRelatedToServiceRequest(@PathVariable Long id);

    @GetMapping("/service-requests/internal/{id}/access")
    boolean hasAccessToServiceRequest(@PathVariable Long id, @RequestParam Long userId, @RequestParam Set<Role> roles);
}
