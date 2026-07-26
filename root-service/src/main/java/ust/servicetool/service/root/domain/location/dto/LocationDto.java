package ust.servicetool.service.root.domain.location.dto;

import ust.servicetool.common.services.validation.group.CreateGroup;
import ust.servicetool.common.services.validation.group.IdRequiredGroup;
import ust.servicetool.common.services.validation.group.UpdateGroup;
import ust.servicetool.service.root.domain.company.dto.CompanyDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.groups.ConvertGroup;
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
public class LocationDto {

    @NotNull(message = "Location's id must not be null", groups = {IdRequiredGroup.class})
    private Long id;
    @NotBlank(message = "Location's name must not be empty", groups = {CreateGroup.class, UpdateGroup.class})
    private String name;
    private String description;
    private String address;
    private Boolean deleted;
    @NotNull(message = "Location's region must not be null", groups = {CreateGroup.class, UpdateGroup.class})
    @ConvertGroup(from = CreateGroup.class, to = IdRequiredGroup.class)
    @ConvertGroup(from = UpdateGroup.class, to = IdRequiredGroup.class)
    @Valid
    private RegionDto region;
    @NotNull(message = "Location's company must not be null", groups = {CreateGroup.class, UpdateGroup.class})
    @ConvertGroup(from = CreateGroup.class, to = IdRequiredGroup.class)
    @ConvertGroup(from = UpdateGroup.class, to = IdRequiredGroup.class)
    @Valid
    private CompanyDto company;
}
