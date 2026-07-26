package ust.servicetool.service.root.domain.user.dto;

import ust.servicetool.common.services.validation.annotation.Email;
import ust.servicetool.common.services.validation.annotation.Phone;
import ust.servicetool.common.services.validation.group.IdRequiredGroup;
import ust.servicetool.service.root.domain.avatar.AvatarSize;
import ust.servicetool.service.root.domain.company.dto.CompanyDto;
import ust.servicetool.service.root.domain.location.dto.LocationDto;
import ust.servicetool.service.root.domain.user.Sex;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.groups.ConvertGroup;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.List;
import java.util.Map;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class CreateContactPersonDto {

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

    @NotNull(message = "Contact person's auth enable flag must not be null")
    private boolean authEnabled;
    @Builder.Default
    private Boolean sendMail = true;
    private String login;
    private String password;
    private Boolean generatePassword;
}
