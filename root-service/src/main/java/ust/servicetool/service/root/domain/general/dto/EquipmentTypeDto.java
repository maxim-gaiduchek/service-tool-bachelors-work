package ust.servicetool.service.root.domain.general.dto;

import ust.servicetool.common.services.domain.lang.LanguageCode;
import ust.servicetool.common.services.validation.annotation.LanguageRequired;
import ust.servicetool.common.services.validation.group.CreateGroup;
import ust.servicetool.common.services.validation.group.IdRequiredGroup;
import ust.servicetool.common.services.validation.group.UpdateGroup;
import ust.servicetool.service.root.domain.unit.UnitType;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class EquipmentTypeDto {

    @NotNull(message = "Equipment type's id must not be null", groups = {IdRequiredGroup.class})
    private Long id;
    @LanguageRequired(value = LanguageCode.EN, message = "Equipment type's name must be at least in English version",
            groups = {CreateGroup.class, UpdateGroup.class})
    private Map<LanguageCode, String> names;
    @NotNull(message = "Equipment type's unit type must not be null", groups = {CreateGroup.class, UpdateGroup.class})
    private UnitType unitType;
    private Map<LanguageCode, String> descriptions;
    private Boolean deleted;
}
