package ust.servicetool.common.services.configuration;

import ust.servicetool.common.services.utils.DateTimeUtils;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;

import java.util.TimeZone;

@Configuration
public class TimeConfig {

    @PostConstruct
    private void started() {
        TimeZone.setDefault(TimeZone.getTimeZone(DateTimeUtils.DEFAULT_TIME_ZONE));
    }
}
