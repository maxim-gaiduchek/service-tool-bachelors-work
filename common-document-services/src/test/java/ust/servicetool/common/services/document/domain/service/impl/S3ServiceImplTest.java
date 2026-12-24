package ust.servicetool.common.services.document.domain.service.impl;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

import java.net.URI;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class S3ServiceImplTest {

    private static final String BUCKET = "test-bucket";
    private static final String PUBLIC_ENDPOINT = "https://service-tool.example.com/storage";

    private S3Presigner s3Presigner;
    private S3ServiceImpl s3Service;

    @BeforeEach
    void setUp() {
        s3Presigner = S3Presigner.builder()
                .region(Region.EU_CENTRAL_1)
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create("test-access-key", "test-secret-key")))
                .build();
        s3Service = new S3ServiceImpl(mock(S3Client.class), s3Presigner);
        ReflectionTestUtils.setField(s3Service, "bucketName", BUCKET);
        ReflectionTestUtils.setField(s3Service, "publicEndpoint", PUBLIC_ENDPOINT);
    }

    @AfterEach
    void tearDown() {
        s3Presigner.close();
    }

    @Test
    void getLink_shouldKeepEncodedObjectName_whenFileNameHasReservedCharacters() {
        var link = URI.create(s3Service.getLink("units/1/documents/report #1?50%.pdf"));

        assertThat(link.getHost()).isEqualTo("service-tool.example.com");
        assertThat(link.getRawPath()).isEqualTo("/storage/units/1/documents/report%20%231%3F50%25.pdf");
        assertThat(link.getPath()).isEqualTo("/storage/units/1/documents/report #1?50%.pdf");
        assertThat(link.getRawFragment()).isNull();
        assertThat(link.getRawQuery()).contains("X-Amz-Signature=");
    }

    @Test
    void getLink_shouldReturnPresignedUrl_whenPublicEndpointIsNotSet() {
        ReflectionTestUtils.setField(s3Service, "publicEndpoint", "");

        var link = URI.create(s3Service.getLink("units/1/documents/report.pdf"));

        assertThat(link.getHost()).isEqualTo(BUCKET + ".s3.eu-central-1.amazonaws.com");
        assertThat(link.getRawPath()).isEqualTo("/units/1/documents/report.pdf");
    }
}
