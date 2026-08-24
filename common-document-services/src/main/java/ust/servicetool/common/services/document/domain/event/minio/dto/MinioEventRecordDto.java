package ust.servicetool.common.services.document.domain.event.minio.dto;

import lombok.Data;

@Data
public class MinioEventRecordDto {

    private String eventVersion;
    private String eventSource;
    private String awsRegion;
    private String eventTime;
    private String eventName;
    private MinioS3Dto s3;
}
