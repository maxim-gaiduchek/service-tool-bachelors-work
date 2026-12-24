package ust.servicetool.service.root.configuration;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Testcontainers;
import ust.servicetool.common.services.amqp.service.AmqpService;
import ust.servicetool.common.services.document.domain.service.FileStorageService;

/**
 * Base class for integration tests that need a database
 * This class sets up the TestContainers configuration and initializes the Spring context
 */
@SpringBootTest
@ActiveProfiles("test")
@Testcontainers
@AutoConfigureMockMvc
@ContextConfiguration(initializers = TestContainersConfiguration.Initializer.class)
@Transactional
public abstract class AbstractIntegrationTest {

    @MockitoBean
    private FileStorageService fileStorageService;
    @MockitoBean
    private AmqpService amqpService;
}
