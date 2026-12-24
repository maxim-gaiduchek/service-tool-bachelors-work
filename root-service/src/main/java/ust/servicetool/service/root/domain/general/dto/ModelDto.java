package ust.servicetool.service.root.domain.general.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.groups.ConvertGroup;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ust.servicetool.common.services.validation.group.CreateGroup;
import ust.servicetool.common.services.validation.group.IdRequiredGroup;
import ust.servicetool.common.services.validation.group.UpdateGroup;
import ust.servicetool.service.root.domain.general.validation.annotation.ExistingOrNewModel;
import ust.servicetool.service.root.domain.general.validation.group.ModelReferenceGroup;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@ExistingOrNewModel(groups = {ModelReferenceGroup.class})
public class ModelDto {

    @NotNull(message = "Model's id must not be null", groups = {IdRequiredGroup.class})
    private Long id;
    @NotBlank(message = "Model's name must not be blank", groups = {CreateGroup.class, UpdateGroup.class})
    @Size(max = 255, message = "Model's name must not be longer than 255 characters",
            groups = {CreateGroup.class, UpdateGroup.class, ModelReferenceGroup.class})
    private String name;
    private String description;
    private Boolean deleted;

    @NotNull(message = "Model's manufacturer must not be null", groups = {CreateGroup.class, UpdateGroup.class})
    @ConvertGroup(from = CreateGroup.class, to = IdRequiredGroup.class)
    @ConvertGroup(from = UpdateGroup.class, to = IdRequiredGroup.class)
    @Valid
    private ManufacturerDto manufacturer;
}
