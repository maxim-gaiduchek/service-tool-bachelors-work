package ust.servicetool.common.services.document.domain.event.minio.dto;

import lombok.Data;

@Data
public class MinioObjectDto {

    private String key;
    private Long size;
    private String eTag;
    private String contentType;
    private MinioUserMetadataDto userMetadata;
    private String sequencer;
}
