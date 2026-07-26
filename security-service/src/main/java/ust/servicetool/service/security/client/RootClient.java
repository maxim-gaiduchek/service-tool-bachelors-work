package ust.servicetool.service.security.client;

import ust.servicetool.common.security.configuration.feign.InternalFeignConfiguration;
import ust.servicetool.common.security.domain.user.dto.UserDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(url = "${feign.root.url}", name = "root-service", configuration = InternalFeignConfiguration.class)
public interface RootClient {

    @GetMapping("/users/internal/{id}")
    UserDto getUserById(@PathVariable Long id);
}
