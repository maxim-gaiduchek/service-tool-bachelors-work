package ust.servicetool.common.services.document.domain.event.minio.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class MinioEventDto {

    @JsonProperty("EventName")
    private String eventName;
    @JsonProperty("Key")
    private String key;
    @JsonProperty("Records")
    private List<MinioEventRecordDto> records;
}
