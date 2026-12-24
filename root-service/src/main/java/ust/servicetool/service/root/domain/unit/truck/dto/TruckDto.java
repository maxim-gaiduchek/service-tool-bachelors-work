package ust.servicetool.service.root.domain.unit.truck.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import ust.servicetool.common.services.validation.group.CreateGroup;
import ust.servicetool.common.services.validation.group.UpdateGroup;
import ust.servicetool.service.root.domain.unit.dto.UnitDto;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class TruckDto extends UnitDto {

    @NotNull(message = "Truck's operation hours must not be null", groups = {CreateGroup.class, UpdateGroup.class})
    @PositiveOrZero(message = "Truck's operation hours must not be less than 0",
            groups = {CreateGroup.class, UpdateGroup.class})
    @Builder.Default
    private Long operatingHours = 0L;
}
