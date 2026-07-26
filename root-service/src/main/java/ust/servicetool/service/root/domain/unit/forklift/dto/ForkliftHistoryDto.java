package ust.servicetool.service.root.domain.unit.forklift.dto;

import ust.servicetool.common.services.domain.dto.BaseInfoDto;
import ust.servicetool.common.services.domain.dto.BaseInfoWithNamesDto;
import ust.servicetool.service.root.domain.history.dto.BaseEntityHistoryDto;
import ust.servicetool.service.root.domain.unit.component.dto.ForkliftComponentHistoryDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class ForkliftHistoryDto implements BaseEntityHistoryDto {

    private Long id;
    private String serialNumber;
    private String model;
    private Integer yearOfProduction;
    private BigDecimal operatingHours;
    private String description;
    private Boolean deleted;
    private BaseInfoDto manufacturer;
    private BaseInfoWithNamesDto equipmentType;
    private BaseInfoDto location;
    private BaseInfoDto contract;
    private List<ForkliftComponentHistoryDto> components;
}
