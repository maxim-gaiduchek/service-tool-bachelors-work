package ust.servicetool.service.chats.domain.document.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ust.servicetool.common.services.document.domain.document.DocumentAccessType;
import ust.servicetool.common.services.document.domain.document.DocumentType;
import ust.servicetool.common.services.document.domain.document.dto.DocumentUploadPartDto;
import ust.servicetool.common.services.validation.group.CreateGroup;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class MessageDocumentDto {

    private Long id;
    private UUID temporaryId;
    private String name;
    @NotEmpty(message = "Message document file name must not be empty", groups = {CreateGroup.class})
    private String fileName;
    @NotNull(message = "Message document size must not be null", groups = {CreateGroup.class})
    @Positive(message = "Message document size must be positive", groups = {CreateGroup.class})
    private Long size;
    private String contentType;
    private DocumentType documentType;
    private DocumentAccessType accessType;
    @Positive(message = "Message document width must be positive", groups = {CreateGroup.class})
    private Integer width;
    @Positive(message = "Message document height must be positive", groups = {CreateGroup.class})
    private Integer height;
    @Positive(message = "Message document duration must be positive", groups = {CreateGroup.class})
    private Double duration;
    @Positive(message = "Message document poster size must be positive", groups = {CreateGroup.class})
    private Long posterSize;
    private String posterContentType;
    private Boolean uploadInParts;
    private ZonedDateTime createdAt;
    private String url;
    private String uploadUrl;
    private List<DocumentUploadPartDto> uploadParts;
    private String posterUrl;
    private String posterUploadUrl;
}
