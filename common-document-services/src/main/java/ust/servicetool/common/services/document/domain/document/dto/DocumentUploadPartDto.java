package ust.servicetool.common.services.document.domain.document.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class DocumentUploadPartDto {

    @NotNull(message = "Upload part number must not be null")
    @Positive(message = "Upload part number must be positive")
    private Integer partNumber;
    private Long size;
    private String url;
    @NotBlank(message = "Upload part ETag must not be empty")
    @JsonProperty("eTag")
    private String eTag;
}
