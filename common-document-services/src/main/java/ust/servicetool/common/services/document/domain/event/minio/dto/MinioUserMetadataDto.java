package ust.servicetool.common.services.document.domain.event.minio.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class MinioUserMetadataDto {

    @JsonProperty("content-type")
    private String contentType;
}
