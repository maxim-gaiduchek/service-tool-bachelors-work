package ust.servicetool.common.services.document.domain.service;

import ust.servicetool.common.services.document.domain.document.Document;
import ust.servicetool.common.services.document.domain.document.DocumentType;
import ust.servicetool.common.services.document.domain.document.dto.DocumentUploadPartDto;

import java.io.InputStream;
import java.util.List;

public interface FileStorageService {

    String getLink(Document document);

    String getLink(String path);

    String getUploadLink(Document document);

    String getUploadLink(String path);

    boolean requiresMultipartUpload(long size);

    String startMultipartUpload(Document document);

    List<DocumentUploadPartDto> getUploadPartLinks(Document document);

    void completeMultipartUpload(Document document, List<DocumentUploadPartDto> parts);

    void abortMultipartUpload(String path, String uploadId);

    String upload(InputStream in, long contentLength, String contentType, DocumentType documentType, String objectName);

    boolean delete(String path);
}
