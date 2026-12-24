package ust.servicetool.service.root.domain.location.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import ust.servicetool.common.services.validation.group.CreateGroup;
import ust.servicetool.common.services.validation.group.IdRequiredGroup;
import ust.servicetool.common.services.validation.group.UpdateGroup;
import ust.servicetool.service.root.domain.company.dto.CompanyDto;
import ust.servicetool.service.root.domain.customfield.constant.CustomFieldConstants;
import ust.servicetool.service.root.domain.customfield.dto.CustomFieldDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.groups.ConvertGroup;
import jakarta.validation.groups.Default;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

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

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Size(max = CustomFieldConstants.MAX_CUSTOM_FIELDS, message = CustomFieldConstants.MAX_CUSTOM_FIELDS_MESSAGE,
            groups = {CreateGroup.class, UpdateGroup.class})
    @ConvertGroup(from = CreateGroup.class, to = Default.class)
    @ConvertGroup(from = UpdateGroup.class, to = Default.class)
    @Valid
    private List<@NotNull(message = CustomFieldConstants.CUSTOM_FIELD_REQUIRED_MESSAGE,
            groups = {CreateGroup.class, UpdateGroup.class})
            CustomFieldDto> customFields;
}
