package ust.servicetool.service.root;

import ust.servicetool.service.root.configuration.AbstractIntegrationTest;
import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class ApplicationTests extends AbstractIntegrationTest {

    @Test
    public void contextLoads() {
        /* loads context */
        assertThat(Boolean.TRUE).isTrue();
    }
}
