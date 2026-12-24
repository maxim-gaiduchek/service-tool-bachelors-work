package ust.servicetool.service.root.domain.general.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import ust.servicetool.common.services.domain.search.dto.BaseSearchRequestDto;
import ust.servicetool.service.root.domain.unit.UnitType;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class ModelSearchRequestDto extends BaseSearchRequestDto {

    private String name;
    private List<Long> manufacturerIds;
    private List<UnitType> unitTypes;
    @Builder.Default
    private Boolean deleted = false;
}
