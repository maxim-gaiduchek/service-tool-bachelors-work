package ust.servicetool.common.services.document.config;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.net.URI;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

class S3ConfigurationTest {

    @Test
    void s3Presigner_shouldUseAws_whenEndpointOverrideIsBlank() {
        var link = presignLink("");

        assertThat(link.getScheme()).isEqualTo("https");
        assertThat(link.getHost()).isEqualTo("test-bucket.s3.eu-central-1.amazonaws.com");
        assertThat(link.getRawPath()).isEqualTo("/documents/report.pdf");
    }

    @Test
    void s3Presigner_shouldUsePathStyleUrlOfEmulator_whenEndpointOverrideIsSet() {
        var link = presignLink("http://localstack:4566");

        assertThat(link.getScheme()).isEqualTo("http");
        assertThat(link.getAuthority()).isEqualTo("localstack:4566");
        assertThat(link.getRawPath()).isEqualTo("/test-bucket/documents/report.pdf");
    }

    private static URI presignLink(String endpointOverride) {
        var configuration = new S3Configuration();
        ReflectionTestUtils.setField(configuration, "region", "eu-central-1");
        ReflectionTestUtils.setField(configuration, "accessKey", "test-access-key");
        ReflectionTestUtils.setField(configuration, "secretKey", "test-secret-key");
        ReflectionTestUtils.setField(configuration, "endpointOverride", endpointOverride);
        try (var presigner = configuration.s3Presigner()) {
            var request = presigner.presignGetObject(presign -> presign
                    .signatureDuration(Duration.ofMinutes(10))
                    .getObjectRequest(get -> get.bucket("test-bucket").key("documents/report.pdf")));
            return URI.create(request.url().toString());
        }
    }
}
