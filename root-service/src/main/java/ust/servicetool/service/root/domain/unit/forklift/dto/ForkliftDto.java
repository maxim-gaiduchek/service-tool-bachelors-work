package ust.servicetool.service.root.domain.unit.forklift.dto;

import ust.servicetool.common.services.validation.group.CreateGroup;
import ust.servicetool.common.services.validation.group.UpdateGroup;
import ust.servicetool.service.root.domain.unit.dto.UnitDto;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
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
public class ForkliftDto extends UnitDto {

    @NotNull(message = "Forklift's operation hours must not be null", groups = {CreateGroup.class, UpdateGroup.class})
    @PositiveOrZero(message = "Forklift's operation hours must not be less than 1900",
            groups = {CreateGroup.class, UpdateGroup.class})
    @Builder.Default
    private BigDecimal operatingHours = BigDecimal.ZERO;
}
