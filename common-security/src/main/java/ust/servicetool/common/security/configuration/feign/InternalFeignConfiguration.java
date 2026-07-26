package ust.servicetool.common.security.configuration.feign;

import ust.servicetool.common.services.exception.handler.CustomErrorDecoder;
import feign.codec.ErrorDecoder;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class InternalFeignConfiguration {

    private final CustomErrorDecoder customErrorDecoder;

    @Bean
    public AuthRequestInterceptor apiKeyRequestInterceptor() {
        return new AuthRequestInterceptor();
    }

    @Bean
    public ErrorDecoder errorDecoder() {
        return customErrorDecoder;
    }
}
