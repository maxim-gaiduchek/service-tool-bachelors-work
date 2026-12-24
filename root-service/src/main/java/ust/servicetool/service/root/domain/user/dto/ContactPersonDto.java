package ust.servicetool.service.root.domain.user.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.groups.ConvertGroup;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.security.domain.user.dto.UserCredentialsDto;
import ust.servicetool.common.services.validation.annotation.Email;
import ust.servicetool.common.services.validation.annotation.Phone;
import ust.servicetool.common.services.validation.group.CreateGroup;
import ust.servicetool.common.services.validation.group.IdRequiredGroup;
import ust.servicetool.common.services.validation.group.UpdateGroup;
import ust.servicetool.service.root.domain.avatar.AvatarSize;
import ust.servicetool.service.root.domain.company.dto.CompanyDto;
import ust.servicetool.service.root.domain.location.dto.LocationDto;
import ust.servicetool.service.root.domain.user.Sex;

import java.util.List;
import java.util.Map;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class ContactPersonDto {

    @NotNull(message = "Contact person's id must not be null", groups = {IdRequiredGroup.class})
    private Long id;
    @NotBlank(message = "Contact person's first name must not be empty", groups = {CreateGroup.class, UpdateGroup.class})
    private String firstName;
    @NotBlank(message = "Contact person's last name must not be empty", groups = {CreateGroup.class, UpdateGroup.class})
    private String lastName;
    private String middleName;
    @NotBlank(message = "Contact person's email must not be empty", groups = {CreateGroup.class, UpdateGroup.class})
    @Email(message = "Contact person's email pattern is invalid", groups = {CreateGroup.class, UpdateGroup.class})
    private String email;
    @NotBlank(message = "Contact person's phone must not be empty", groups = {CreateGroup.class, UpdateGroup.class})
    @Phone(message = "Contact person's phone pattern is invalid", groups = {CreateGroup.class, UpdateGroup.class})
    private String phone;
    @NotNull(message = "Contact person's sex must not be null", groups = {CreateGroup.class, UpdateGroup.class})
    private Sex sex;
    private Map<AvatarSize, String> avatars;
    private Boolean deleted;
    @NotNull(message = "Contact person's company must not be null", groups = {CreateGroup.class, UpdateGroup.class})
    @ConvertGroup(from = CreateGroup.class, to = IdRequiredGroup.class)
    @ConvertGroup(from = UpdateGroup.class, to = IdRequiredGroup.class)
    @Valid
    private CompanyDto company;
    @ConvertGroup(from = CreateGroup.class, to = IdRequiredGroup.class)
    @ConvertGroup(from = UpdateGroup.class, to = IdRequiredGroup.class)
    @Valid
    private List<LocationDto> locations;
    private List<Role> roles;

    private UserCredentialsDto credentials;
}
