package ust.servicetool.service.root.client;

import ust.servicetool.common.security.configuration.feign.InternalFeignConfiguration;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(url = "${feign.security.url}", name = "security-service", configuration = InternalFeignConfiguration.class)
public interface SecurityClient {
}
