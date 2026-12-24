package ust.servicetool.service.root.domain.unit.dto;

import ust.servicetool.common.services.domain.search.dto.BaseSearchRequestDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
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
    private String model;
    private Integer yearOfProductionMin;
    private Integer yearOfProductionMax;
    @Builder.Default
    private Boolean deleted = false;
    private List<Long> modelIds;
    private List<Long> manufacturerIds;
    private List<Long> equipmentTypeIds;
    private List<Long> contractIds;
    private List<Long> locationIds;
    private List<Long> regionIds;
    private List<Long> companyIds;
}
