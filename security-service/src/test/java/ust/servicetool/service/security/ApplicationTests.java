package ust.servicetool.service.security;

import org.junit.jupiter.api.Test;
import ust.servicetool.service.security.configuration.AbstractIntegrationTest;

import static org.assertj.core.api.Assertions.assertThat;

class ApplicationTests extends AbstractIntegrationTest {

    @Test
    void contextLoads() {
        assertThat(Boolean.TRUE).isTrue();
    }
}
