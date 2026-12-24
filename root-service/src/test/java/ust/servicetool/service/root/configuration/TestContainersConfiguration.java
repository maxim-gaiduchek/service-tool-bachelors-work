package ust.servicetool.service.root.configuration;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.localstack.LocalStackContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import java.util.HashMap;
import java.util.Map;

/**
 * TestContainers configuration for integration tests
 * This class sets up a PostgreSQL container for integration tests
 */
@TestConfiguration
public class TestContainersConfiguration {

    @Container
    public static final PostgreSQLContainer postgreSQLContainer = new PostgreSQLContainer("postgres:14-alpine")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    @Container
    public static final LocalStackContainer localStackContainer = new LocalStackContainer(
            DockerImageName.parse("localstack/localstack:3.8.1")
    ).withServices("s3");

    static {
        postgreSQLContainer.start();
        localStackContainer.start();
    }

    private static Map<String, Object> createConnectionConfiguration() {
        Map<String, Object> properties = new HashMap<>();

        properties.put("spring.datasource.url", postgreSQLContainer.getJdbcUrl());
        properties.put("spring.datasource.username", postgreSQLContainer.getUsername());
        properties.put("spring.datasource.password", postgreSQLContainer.getPassword());

        properties.put("spring.flyway.user", postgreSQLContainer.getUsername());
        properties.put("spring.flyway.password", postgreSQLContainer.getPassword());
        properties.put("spring.flyway.url", postgreSQLContainer.getJdbcUrl());

        properties.put("aws.region", localStackContainer.getRegion());
        properties.put("aws.access-key-id", localStackContainer.getAccessKey());
        properties.put("aws.secret-access-key", localStackContainer.getSecretKey());
        properties.put("aws.credentials.access-key", localStackContainer.getAccessKey());
        properties.put("aws.credentials.secret-key", localStackContainer.getSecretKey());
        properties.put("aws.s3.endpoint",
                localStackContainer.getEndpoint().toString());
        properties.put("aws.s3.bucket.name", "test-bucket");

        return properties;
    }

    /**
     * ApplicationContextInitializer to set up the TestContainers properties
     */
    public static class Initializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {

        @Override
        public void initialize(ConfigurableApplicationContext applicationContext) {
            ConfigurableEnvironment environment = applicationContext.getEnvironment();
            MapPropertySource testContainers = new MapPropertySource(
                    "testcontainers",
                    createConnectionConfiguration()
            );
            environment.getPropertySources().addFirst(testContainers);
        }
    }
}
