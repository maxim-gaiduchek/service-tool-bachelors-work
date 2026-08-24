package ust.servicetool.common.services.document.domain.event.minio.dto;

import lombok.Data;

@Data
public class MinioS3Dto {

    private String s3SchemaVersion;
    private String configurationId;
    private MinioBucketDto bucket;
    private MinioObjectDto object;
}
