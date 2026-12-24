package ust.servicetool.service.root.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import ust.servicetool.common.security.configuration.feign.InternalFeignConfiguration;
import ust.servicetool.common.security.domain.user.dto.UserCredentialsDto;

@FeignClient(url = "${feign.security.url}", name = "security-service", configuration = InternalFeignConfiguration.class)
public interface SecurityClient {

    @PostMapping("/users/auth/internal")
    void createUserAuth(@RequestBody UserCredentialsDto credentialsDto);

    @PutMapping("/users/auth/internal")
    void updateUserAuth(@RequestBody UserCredentialsDto credentialsDto);

    @PostMapping("/users/auth/internal/email-check")
    void checkEmailAvailability(@RequestBody UserCredentialsDto credentialsDto);
}
