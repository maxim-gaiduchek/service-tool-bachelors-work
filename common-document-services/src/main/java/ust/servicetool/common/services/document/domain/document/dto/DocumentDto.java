package ust.servicetool.common.services.document.domain.document.dto;

import ust.servicetool.common.services.document.domain.document.DocumentAccessType;
import ust.servicetool.common.services.document.domain.document.DocumentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.ZonedDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class DocumentDto {

    private Long id;
    private String name;
    private String fileName;
    private Long size;
    private DocumentType documentType;
    private String description;
    private DocumentAccessType accessType;
    private String s3ObjectName;
    private Integer width;
    private Integer height;
    private String contentType;
    private Double duration;
    private ZonedDateTime createdAt;
}
