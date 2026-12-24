package ust.servicetool.service.root.domain.unit.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import ust.servicetool.common.services.domain.dto.BaseInfoWithDeletedDto;
import ust.servicetool.common.services.validation.group.IdRequiredGroup;
import ust.servicetool.service.root.domain.unit.UnitType;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class UnitBaseInfoDto {

    @NotNull(message = "Unit's id must not be null", groups = {IdRequiredGroup.class})
    private Long id;
    private String serialNumber;
    private BaseInfoWithDeletedDto model;
    private UnitType type;
    private Boolean deleted;
}
