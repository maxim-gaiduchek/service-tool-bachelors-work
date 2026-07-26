package ust.servicetool.common.services.document.domain.config;

import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MinioConfiguration {

    @Value("${minio.endpoint}")
    private String endpoint;
    @Value("${minio.client.user}")
    private String user;
    @Value("${minio.client.password}")
    private String password;
    @Value("${minio.client.region}")
    private String region;
    @Value("${minio.bucket.name}")
    private String bucketName;

    @SneakyThrows
    @Bean
    public MinioClient minioClient() {
        var client = MinioClient.builder()
                .endpoint(endpoint)
                .credentials(user, password)
                .region(region)
                .build();
        var found = client.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
        if (!found) {
            client.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
        }
        return client;
    }
}
