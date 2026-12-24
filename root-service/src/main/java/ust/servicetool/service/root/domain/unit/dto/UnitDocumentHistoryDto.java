package ust.servicetool.service.root.domain.unit.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import ust.servicetool.service.root.domain.history.dto.BaseEntityHistoryDto;
import ust.servicetool.service.root.domain.unit.UnitDocumentType;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class UnitDocumentHistoryDto implements BaseEntityHistoryDto {

    private Long id;
    private String name;
    private String description;
    private UnitDocumentType type;
    private String link;
    private String fileName;
}
