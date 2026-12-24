package ust.servicetool.service.root.domain.user.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.groups.ConvertGroup;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import ust.servicetool.common.security.domain.user.dto.UserCredentialsDto;
import ust.servicetool.common.services.validation.annotation.Email;
import ust.servicetool.common.services.validation.annotation.Phone;
import ust.servicetool.common.services.validation.group.IdRequiredGroup;
import ust.servicetool.common.services.validation.group.UpdateGroup;
import ust.servicetool.service.root.domain.avatar.AvatarSize;
import ust.servicetool.service.root.domain.company.dto.CompanyDto;
import ust.servicetool.service.root.domain.customfield.constant.CustomFieldConstants;
import ust.servicetool.service.root.domain.customfield.dto.CustomFieldDto;
import ust.servicetool.service.root.domain.location.dto.LocationDto;
import ust.servicetool.service.root.domain.user.Sex;

import java.util.List;
import java.util.Map;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class UpdateContactPersonDto {

    @NotBlank(message = "Contact person's first name must not be empty")
    private String firstName;
    @NotBlank(message = "Contact person's last name must not be empty")
    private String lastName;
    private String middleName;
    @NotBlank(message = "Contact person's email must not be empty")
    @Email(message = "Contact person's email format is invalid")
    private String email;
    @NotBlank(message = "Contact person's phone must not be empty")
    @Phone(message = "Contact person's phone format is invalid")
    private String phone;
    @NotNull(message = "Contact person's sex must not be null")
    private Sex sex;
    private Map<AvatarSize, String> avatars;
    @NotNull(message = "Contact person's company must not be null")
    @ConvertGroup(to = IdRequiredGroup.class)
    @Valid
    private CompanyDto company;
    @ConvertGroup(to = IdRequiredGroup.class)
    @Valid
    private List<LocationDto> locations;

    @ConvertGroup(to = UpdateGroup.class)
    @Valid
    private UserCredentialsDto credentials;

    @Size(max = CustomFieldConstants.MAX_CUSTOM_FIELDS, message = CustomFieldConstants.MAX_CUSTOM_FIELDS_MESSAGE)
    @Valid
    private List<@NotNull(message = CustomFieldConstants.CUSTOM_FIELD_REQUIRED_MESSAGE) CustomFieldDto> customFields;
}
