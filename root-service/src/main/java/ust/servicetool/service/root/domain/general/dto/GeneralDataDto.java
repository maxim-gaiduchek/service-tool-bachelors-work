package ust.servicetool.service.root.domain.general.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import ust.servicetool.service.root.domain.location.dto.RegionDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GeneralDataDto {

    private List<RegionDto> regions;
    private List<ManufacturerDto> manufacturers;
    private List<ModelDto> models;
    private List<EquipmentTypeDto> equipmentTypes;
    private List<ServiceRequestTypeDto> serviceRequestTypes;
    private List<ServiceRequestStatusDto> serviceRequestStatuses;
}
