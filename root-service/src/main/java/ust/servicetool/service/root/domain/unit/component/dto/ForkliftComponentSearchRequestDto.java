package ust.servicetool.service.root.domain.unit.component.dto;

import ust.servicetool.service.root.domain.unit.dto.UnitSearchRequestDto;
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
public class ForkliftComponentSearchRequestDto extends UnitSearchRequestDto {

    private List<Long> forkliftIds;
}
