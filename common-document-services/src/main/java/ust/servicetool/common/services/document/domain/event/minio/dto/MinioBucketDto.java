package ust.servicetool.common.services.document.domain.event.minio.dto;

import lombok.Data;

@Data
public class MinioBucketDto {

    private String name;
    private MinioOwnerIdentityDto ownerIdentity;
    private String arn;
}
