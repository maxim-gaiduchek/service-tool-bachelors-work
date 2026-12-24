package ust.servicetool.service.root;

import org.junit.jupiter.api.Test;
import ust.servicetool.service.root.configuration.AbstractIntegrationTest;

import static org.assertj.core.api.Assertions.assertThat;

class ApplicationTests extends AbstractIntegrationTest {

    @Test
    void contextLoads() {
        assertThat(Boolean.TRUE).isTrue();
    }
}
