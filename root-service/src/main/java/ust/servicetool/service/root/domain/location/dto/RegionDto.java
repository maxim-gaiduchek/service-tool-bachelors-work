package ust.servicetool.service.root.domain.location.dto;

import ust.servicetool.common.services.validation.group.CreateGroup;
import ust.servicetool.common.services.validation.group.IdRequiredGroup;
import ust.servicetool.common.services.validation.group.UpdateGroup;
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
public class RegionDto {

    @NotNull(message = "Region's id must not be null", groups = {IdRequiredGroup.class})
    private Long id;
    @NotBlank(message = "Region's name must not be empty", groups = {CreateGroup.class, UpdateGroup.class})
    private String name;
    private String description;
    private Boolean deleted;
}
