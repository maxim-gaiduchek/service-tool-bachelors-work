package ust.servicetool.service.root.domain.unit.truck.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import ust.servicetool.service.root.domain.unit.dto.UnitSearchRequestDto;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class TruckSearchRequestDto extends UnitSearchRequestDto {

    private Long operatingHoursMin;
    private Long operatingHoursMax;
}
