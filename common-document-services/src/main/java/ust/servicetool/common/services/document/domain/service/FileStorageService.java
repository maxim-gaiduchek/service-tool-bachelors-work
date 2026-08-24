package ust.servicetool.common.services.document.domain.service;

import ust.servicetool.common.services.document.domain.document.Document;

import java.io.InputStream;

public interface FileStorageService {

    String getLink(Document document);

    String getLink(String path);

    String getUploadLink(Document document);

    String getUploadLink(String path);

    String upload(InputStream in, String contentType, String path);

    boolean delete(String path);
}
