package ust.servicetool.service.root.domain.unit.dto;

import ust.servicetool.common.services.domain.search.dto.BaseSearchRequestDto;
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
public class UnitSearchRequestDto extends BaseSearchRequestDto {

    private String serialNumber;
    private Boolean deleted;
    private List<Long> manufacturerIds;
    private List<Long> equipmentTypeIds;
    private List<Long> contractIds;
    private List<Long> locationIds;
    private List<Long> regionIds;
    private List<Long> companyIds;
}
