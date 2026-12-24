package ust.servicetool.common.services.document.domain.service.impl;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.CompletedPart;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.NoSuchUploadException;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.UploadPartPresignRequest;
import ust.servicetool.common.services.document.domain.document.Document;
import ust.servicetool.common.services.document.domain.document.DocumentType;
import ust.servicetool.common.services.document.domain.document.dto.DocumentUploadPartDto;
import ust.servicetool.common.services.document.domain.exception.code.S3ExceptionCode;
import ust.servicetool.common.services.document.domain.service.FileStorageService;
import ust.servicetool.common.services.exception.FileStorageException;

import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
public class S3ServiceImpl implements FileStorageService {

    private static final Duration DOCUMENT_LINK_EXPIRY = Duration.ofMinutes(10);
    private static final Duration VIDEO_LINK_EXPIRY = Duration.ofHours(3);
    private static final Duration UPLOAD_PART_LINK_EXPIRY = Duration.ofHours(6);
    private static final long MULTIPART_UPLOAD_THRESHOLD = 64L * 1024 * 1024;
    private static final long MIN_UPLOAD_PART_SIZE = 16L * 1024 * 1024;
    private static final int MAX_UPLOAD_PARTS = 10_000;

    @Value("${aws.s3.public-endpoint}")
    private String publicEndpoint;
    @Value("${aws.s3.bucket.name}")
    private String bucketName;

    private final S3Client s3Client;
    private final S3Presigner s3Presigner;

    @Override
    public String getLink(Document document) {
        if (document == null) {
            return null;
        }
        return getLink(document.getS3ObjectName(), fetchLinkExpiry(document.getDocumentType()));
    }

    @Override
    public String getLink(String objectName) {
        return getLink(objectName, DOCUMENT_LINK_EXPIRY);
    }

    @Override
    public String getUploadLink(Document document) {
        if (document == null) {
            return null;
        }
        return getUploadLink(document.getS3ObjectName(), document.getContentType(), document.getSize());
    }

    @Override
    public String getUploadLink(String objectName) {
        return getUploadLink(objectName, null, null);
    }

    @Override
    public boolean requiresMultipartUpload(long size) {
        return size > MULTIPART_UPLOAD_THRESHOLD;
    }

    @Override
    public String startMultipartUpload(Document document) {
        try {
            return s3Client.createMultipartUpload(request -> request
                            .bucket(bucketName)
                            .key(document.getS3ObjectName())
                            .contentType(document.getContentType()))
                    .uploadId();
        } catch (Exception e) {
            throw new FileStorageException(S3ExceptionCode.FAIL_TO_START_MULTIPART_UPLOAD, e);
        }
    }

    @Override
    public List<DocumentUploadPartDto> getUploadPartLinks(Document document) {
        var size = document.getSize();
        var partSize = fetchUploadPartSize(size);
        var partsCount = (int) ((size + partSize - 1) / partSize);
        return IntStream.rangeClosed(1, partsCount)
                .mapToObj(partNumber -> {
                    var partContentLength = Math.min(partSize, size - (partNumber - 1) * partSize);
                    var url = getUploadPartLink(document, partNumber, partContentLength);
                    return DocumentUploadPartDto.builder()
                            .partNumber(partNumber)
                            .size(partContentLength)
                            .url(url)
                            .build();
                })
                .toList();
    }

    @Override
    public void completeMultipartUpload(Document document, List<DocumentUploadPartDto> parts) {
        try {
            var completedParts = parts.stream()
                    .sorted(Comparator.comparing(DocumentUploadPartDto::getPartNumber))
                    .map(part -> CompletedPart.builder()
                            .partNumber(part.getPartNumber())
                            .eTag(part.getETag())
                            .build())
                    .toList();
            s3Client.completeMultipartUpload(request -> request
                    .bucket(bucketName)
                    .key(document.getS3ObjectName())
                    .uploadId(document.getS3UploadId())
                    .multipartUpload(upload -> upload.parts(completedParts)));
        } catch (Exception e) {
            throw new FileStorageException(S3ExceptionCode.FAIL_TO_COMPLETE_MULTIPART_UPLOAD, e);
        }
    }

    @Override
    public void abortMultipartUpload(String objectName, String uploadId) {
        try {
            s3Client.abortMultipartUpload(request -> request
                    .bucket(bucketName)
                    .key(objectName)
                    .uploadId(uploadId));
        } catch (NoSuchUploadException ignored) {
            return;
        } catch (Exception e) {
            throw new FileStorageException(S3ExceptionCode.FAIL_TO_ABORT_MULTIPART_UPLOAD, e);
        }
    }

    @Override
    public String upload(InputStream in, long contentLength, String contentType, DocumentType documentType, String objectName) {
        try {
            var putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(objectName)
                    .contentType(contentType)
                    .cacheControl(buildCacheControl(documentType))
                    .build();
            s3Client.putObject(putObjectRequest, RequestBody.fromInputStream(in, contentLength));
            return objectName;
        } catch (Exception e) {
            throw new FileStorageException(S3ExceptionCode.FAIL_TO_UPLOAD_DOCUMENT, e);
        }
    }

    @Override
    public boolean delete(String objectName) {
        try {
            s3Client.headObject(request -> request.bucket(bucketName).key(objectName));
            s3Client.deleteObject(request -> request.bucket(bucketName).key(objectName));
            return true;
        } catch (NoSuchKeyException e) {
            return false;
        } catch (Exception e) {
            throw new FileStorageException(S3ExceptionCode.FAIL_TO_DELETE_DOCUMENT, e);
        }
    }

    private String getLink(String objectName, Duration expiry) {
        try {
            var presignRequest = GetObjectPresignRequest.builder()
                    .signatureDuration(expiry)
                    .getObjectRequest(request -> request.bucket(bucketName).key(objectName))
                    .build();
            return toPublicUrl(s3Presigner.presignGetObject(presignRequest).url());
        } catch (Exception e) {
            throw new FileStorageException(S3ExceptionCode.FAIL_TO_PRESIGN_LINK_DOCUMENT, e);
        }
    }

    private String getUploadLink(String objectName, String contentType, Long contentLength) {
        try {
            var presignRequest = PutObjectPresignRequest.builder()
                    .signatureDuration(DOCUMENT_LINK_EXPIRY)
                    .putObjectRequest(request -> request
                            .bucket(bucketName)
                            .key(objectName)
                            .contentType(contentType)
                            .contentLength(contentLength))
                    .build();
            return toPublicUrl(s3Presigner.presignPutObject(presignRequest).url());
        } catch (Exception e) {
            throw new FileStorageException(S3ExceptionCode.FAIL_TO_PRESIGN_LINK_DOCUMENT, e);
        }
    }

    private String getUploadPartLink(Document document, int partNumber, long contentLength) {
        try {
            var objectName = document.getS3ObjectName();
            var presignRequest = UploadPartPresignRequest.builder()
                    .signatureDuration(UPLOAD_PART_LINK_EXPIRY)
                    .uploadPartRequest(request -> request
                            .bucket(bucketName)
                            .key(objectName)
                            .uploadId(document.getS3UploadId())
                            .partNumber(partNumber)
                            .contentLength(contentLength))
                    .build();
            return toPublicUrl(s3Presigner.presignUploadPart(presignRequest).url());
        } catch (Exception e) {
            throw new FileStorageException(S3ExceptionCode.FAIL_TO_PRESIGN_LINK_DOCUMENT, e);
        }
    }

    private String toPublicUrl(URL url) throws Exception {
        if (StringUtils.isBlank(publicEndpoint)) {
            return url.toString();
        }
        var publicEndpointUri = URI.create(publicEndpoint);
        var presignedUri = url.toURI();
        return UriComponentsBuilder.fromUri(presignedUri)
                .scheme(publicEndpointUri.getScheme())
                .host(publicEndpointUri.getHost())
                .port(publicEndpointUri.getPort())
                .replacePath(StringUtils.removeEnd(publicEndpointUri.getRawPath(), "/") + presignedUri.getRawPath())
                .build(true)
                .toUriString();
    }

    private long fetchUploadPartSize(long size) {
        var minPartSizeForLimit = (size + MAX_UPLOAD_PARTS - 1) / MAX_UPLOAD_PARTS;
        return Math.max(MIN_UPLOAD_PART_SIZE, minPartSizeForLimit);
    }

    private Duration fetchLinkExpiry(DocumentType documentType) {
        if (DocumentType.VIDEO.equals(documentType)) {
            return VIDEO_LINK_EXPIRY;
        }
        return DOCUMENT_LINK_EXPIRY;
    }

    private String buildCacheControl(DocumentType documentType) {
        if (!DocumentType.IMAGE.equals(documentType)) {
            return null;
        }
        return "public, max-age=%d".formatted(DOCUMENT_LINK_EXPIRY.toSeconds());
    }
}
