package ust.servicetool.service.root.domain.unit.component.dto;

import ust.servicetool.common.services.domain.search.dto.BaseSearchResultDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class ForkliftComponentSearchResultDto extends BaseSearchResultDto {

    private List<ForkliftComponentDto> forkliftComponents;
}
