package ust.servicetool.service.root.domain.unit.component.dto;

import ust.servicetool.common.services.domain.dto.BaseInfoDto;
import ust.servicetool.common.services.domain.dto.BaseInfoWithNamesDto;
import ust.servicetool.service.root.domain.history.dto.BaseEntityHistoryDto;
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
public class ForkliftComponentHistoryDto implements BaseEntityHistoryDto {

    private Long id;
    private String serialNumber;
    private String model;
    private Integer yearOfProduction;
    private String description;
    private Boolean deleted;
    private BaseInfoDto manufacturer;
    private BaseInfoWithNamesDto equipmentType;
    private BaseInfoDto location;
    private BaseInfoDto contract;
}
