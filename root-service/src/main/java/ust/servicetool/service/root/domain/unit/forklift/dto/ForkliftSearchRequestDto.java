package ust.servicetool.service.root.domain.unit.forklift.dto;

import ust.servicetool.service.root.domain.unit.dto.UnitSearchRequestDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class ForkliftSearchRequestDto extends UnitSearchRequestDto {

    private BigDecimal operatingHoursMin;
    private BigDecimal operatingHoursMax;
}
