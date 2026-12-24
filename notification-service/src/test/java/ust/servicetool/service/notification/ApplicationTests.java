package ust.servicetool.service.notification;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ActiveProfiles;

import javax.sql.DataSource;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class ApplicationTests {

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    void contextLoads_withoutDatabase() {
        assertThat(applicationContext.getBeanNamesForType(DataSource.class)).isEmpty();
    }

    @Test
    void contextLoads_withoutMailHealthIndicator() {
        assertThat(applicationContext.containsBean("mailHealthContributor")).isFalse();
    }
}
