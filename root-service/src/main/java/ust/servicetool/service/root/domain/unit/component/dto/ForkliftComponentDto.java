package ust.servicetool.service.root.domain.unit.component.dto;

import lombok.AllArgsConstructor;
import ust.servicetool.service.root.domain.unit.dto.UnitBaseInfoDto;
import ust.servicetool.service.root.domain.unit.dto.UnitDto;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class ForkliftComponentDto extends UnitDto {

    private UnitBaseInfoDto forklift;
}
