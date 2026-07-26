package ust.servicetool.service.root.domain.unit.dto;

import ust.servicetool.common.services.document.domain.document.dto.DocumentDto;
import ust.servicetool.common.services.validation.group.CreateGroup;
import ust.servicetool.service.root.domain.unit.UnitDocumentType;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.time.ZonedDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class UnitDocumentDto {

    private Long id;
    @NotBlank(message = "Unit document's name must not be blank", groups = {CreateGroup.class})
    private String name;
    private String description;
    private UnitDocumentType type;
    private String link;
    private DocumentDto document;
    private ZonedDateTime createdAt;
}
