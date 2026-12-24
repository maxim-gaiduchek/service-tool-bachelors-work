package ust.servicetool.service.chats.domain.document.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ust.servicetool.common.services.document.domain.document.dto.DocumentUploadPartDto;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class CompleteMessageDocumentUploadDto {

    @NotEmpty(message = "Uploaded parts must not be empty")
    @Valid
    private List<DocumentUploadPartDto> parts;
}
