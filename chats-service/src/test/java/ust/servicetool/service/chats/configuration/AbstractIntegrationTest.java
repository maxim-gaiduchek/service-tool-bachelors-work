package ust.servicetool.service.chats.configuration;

import ust.servicetool.common.services.amqp.service.AmqpService;
import ust.servicetool.common.services.document.domain.service.FileStorageService;
import ust.servicetool.common.services.sqs.listener.S3EventSqsConsumer;
import ust.servicetool.service.chats.client.RootClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Testcontainers;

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
    private RootClient rootClient;
    @MockitoBean
    private S3EventSqsConsumer s3EventSqsConsumer;
    @MockitoBean
    private AmqpService amqpService;
}
