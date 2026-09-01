package ust.servicetool.common.services.document.domain.service.impl;

import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.StatObjectArgs;
import io.minio.errors.ErrorResponseException;
import io.minio.http.Method;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ust.servicetool.common.services.document.domain.document.Document;
import ust.servicetool.common.services.document.domain.document.DocumentType;
import ust.servicetool.common.services.document.domain.exception.code.MinioExceptionCode;
import ust.servicetool.common.services.document.domain.service.FileStorageService;
import ust.servicetool.common.services.exception.MinioException;

import java.io.InputStream;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MinioServiceImpl implements FileStorageService {

    private static final String MINIO_NO_SUCH_KEY = "NoSuchKey";

    private static final int DOCUMENT_LINK_EXPIRY = 10 * 60; // 10 min
    private static final long OBJECT_SIZE = -1L;
    private static final long PART_SIZE = 10 * 1024 * 1024L; // 2 GiB

    @Value("${minio.endpoint}")
    private String endpoint;
    @Value("${minio.url}")
    private String url;
    @Value("${minio.bucket.name}")
    private String bucketName;

    private final MinioClient minioClient;

    @Override
    public String getLink(Document document) {
        if (document == null) {
            return null;
        }
        return getLink(document.getS3ObjectName());
    }

    @Override
    public String getLink(String objectName) {
        try {
            var args = GetPresignedObjectUrlArgs.builder()
                    .object(objectName)
                    .bucket(bucketName)
                    .method(Method.GET)
                    .expiry(DOCUMENT_LINK_EXPIRY)
                    .build();
            return minioClient.getPresignedObjectUrl(args)
                    .replaceFirst(endpoint, url);
        } catch (Exception e) {
            throw new MinioException(MinioExceptionCode.FAIL_TO_PRESIGN_LINK_DOCUMENT, e);
        }
    }

    @Override
    public String getUploadLink(Document document) {
        if (document == null) {
            return null;
        }
        return getUploadLink(document.getS3ObjectName());
    }

    @Override
    public String getUploadLink(String objectName) {
        try {
            var args = GetPresignedObjectUrlArgs.builder()
                    .object(objectName)
                    .bucket(bucketName)
                    .method(Method.PUT)
                    .expiry(DOCUMENT_LINK_EXPIRY)
                    .build();
            return minioClient.getPresignedObjectUrl(args)
                    .replaceFirst(endpoint, url);
        } catch (Exception e) {
            throw new MinioException(MinioExceptionCode.FAIL_TO_PRESIGN_LINK_DOCUMENT, e);
        }
    }

    @Override
    public String upload(InputStream in, String contentType, DocumentType documentType, String objectName) {
        try {
            var headers = createCacheControlHeader(documentType);
            var args = PutObjectArgs.builder()
                    .object(objectName)
                    .bucket(bucketName)
                    .stream(in, OBJECT_SIZE, PART_SIZE)
                    .contentType(contentType)
                    .headers(headers)
                    .build();
            var response = minioClient.putObject(args);
            return response.object();
        } catch (Exception e) {
            throw new MinioException(MinioExceptionCode.FAIL_TO_UPLOAD_DOCUMENT, e);
        }
    }

    @Override
    public boolean delete(String objectName) {
        try {
            var statArgs = StatObjectArgs.builder()
                    .object(objectName)
                    .bucket(bucketName)
                    .build();
            minioClient.statObject(statArgs);
            var removeArgs = RemoveObjectArgs.builder()
                    .object(objectName)
                    .bucket(bucketName)
                    .build();
            minioClient.removeObject(removeArgs);
            return true;
        } catch (ErrorResponseException e) {
            if (MINIO_NO_SUCH_KEY.equals(e.errorResponse().code())) {
                return false;
            }
            throw new MinioException(MinioExceptionCode.FAIL_TO_DELETE_DOCUMENT, e);
        } catch (Exception e) {
            throw new MinioException(MinioExceptionCode.FAIL_TO_DELETE_DOCUMENT, e);
        }
    }

    private Map<String, String> createCacheControlHeader(DocumentType documentType) {
        if (!DocumentType.IMAGE.equals(documentType)) {
            return Map.of();
        }
        return Map.of(
                "Cache-Control", "private, max-age=%d".formatted(DOCUMENT_LINK_EXPIRY)
        );
    }
}
