package ust.servicetool.common.services.configuration;

import ust.servicetool.common.services.domain.error.mapper.AbstractErrorParamMapper;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DefaultErrorParamMapperConfiguration {

    @Bean
    @ConditionalOnMissingBean(AbstractErrorParamMapper.class)
    public AbstractErrorParamMapper defaultErrorParamMapper() {
        return new AbstractErrorParamMapper();
    }
}
