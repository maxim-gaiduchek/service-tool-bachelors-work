package ust.servicetool.service.root.domain.general.dto;

import ust.servicetool.common.services.validation.group.CreateGroup;
import ust.servicetool.common.services.validation.group.IdRequiredGroup;
import ust.servicetool.common.services.validation.group.UpdateGroup;
import ust.servicetool.service.root.domain.unit.UnitType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class ManufacturerDto {

    @NotNull(message = "Manufacturer's id must not be null", groups = {IdRequiredGroup.class})
    private Long id;
    @NotBlank(message = "Manufacturer's name must not be blank", groups = {CreateGroup.class, UpdateGroup.class})
    private String name;
    @NotNull(message = "Manufacturer's unit type must not be null", groups = {CreateGroup.class, UpdateGroup.class})
    private UnitType unitType;
    private String description;
    private Boolean deleted;
}
