package ust.servicetool.service.root.domain.customfield.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import ust.servicetool.service.root.domain.history.dto.BaseEntityHistoryDto;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@FieldNameConstants
public class CustomFieldsHistoryDto implements BaseEntityHistoryDto {

    private Long id;
    private List<CustomFieldHistoryDto> customFields;
}
