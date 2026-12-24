package ust.servicetool.service.root.domain.company.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import ust.servicetool.common.services.validation.group.CreateGroup;
import ust.servicetool.common.services.validation.group.IdRequiredGroup;
import ust.servicetool.common.services.validation.group.UpdateGroup;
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
public class CompanyDto {

    @NotNull(message = "Company's id must not be null", groups = {IdRequiredGroup.class})
    private Long id;
    @NotBlank(message = "Company's name must not be empty", groups = {CreateGroup.class, UpdateGroup.class})
    private String name;
    private String description;
    @NotBlank(message = "Company's address must not be empty", groups = {CreateGroup.class, UpdateGroup.class})
    private String address;
    @Size(max = 255, message = "Company's registration number must be at most 255 characters long",
            groups = {CreateGroup.class, UpdateGroup.class})
    private String registrationNumber;
    private Boolean deleted;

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
