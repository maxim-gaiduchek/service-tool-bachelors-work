package ust.servicetool.service.root.domain.unit.truck.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ust.servicetool.common.services.domain.dto.BaseInfoWithDeletedDto;
import ust.servicetool.common.services.domain.dto.BaseInfoWithNamesDto;
import ust.servicetool.service.root.domain.contract.dto.ContractBaseInfoDto;
import ust.servicetool.service.root.domain.history.dto.BaseEntityHistoryDto;
import ust.servicetool.service.root.domain.unit.dto.UnitBaseInfoDto;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class TruckHistoryDto implements BaseEntityHistoryDto {

    private Long id;
    private String serialNumber;
    private BaseInfoWithDeletedDto model;
    private Integer yearOfProduction;
    private Long operatingHours;
    private String description;
    private Boolean deleted;
    private BaseInfoWithDeletedDto manufacturer;
    private BaseInfoWithNamesDto equipmentType;
    private BaseInfoWithDeletedDto location;
    private ContractBaseInfoDto contract;
    private List<UnitBaseInfoDto> attachments;
}
