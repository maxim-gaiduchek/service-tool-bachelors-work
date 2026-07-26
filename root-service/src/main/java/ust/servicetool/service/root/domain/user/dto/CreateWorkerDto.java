package ust.servicetool.service.root.domain.user.dto;

import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.services.validation.annotation.Email;
import ust.servicetool.common.services.validation.annotation.Phone;
import ust.servicetool.common.services.validation.group.IdRequiredGroup;
import ust.servicetool.service.root.domain.avatar.AvatarSize;
import ust.servicetool.service.root.domain.location.dto.RegionDto;
import ust.servicetool.service.root.domain.user.Sex;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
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
import java.util.Set;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class CreateWorkerDto {

    @NotBlank(message = "Worker's first name must not be empty")
    private String firstName;
    @NotBlank(message = "Worker's last name must not be empty")
    private String lastName;
    private String middleName;
    @NotNull(message = "Workers's sex must not be null")
    private Sex sex;
    @NotBlank(message = "Worker's email must not be empty")
    @Email(message = "Worker's email format is invalid")
    private String email;
    @NotBlank(message = "Worker's phone must not be empty")
    @Phone(message = "Worker's phone format is invalid")
    private String phone;
    @NotEmpty(message = "Worker's roles must not be empty")
    private Set<Role> roles;
    @NotEmpty(message = "Worker's regions must not be empty")
    @ConvertGroup(to = IdRequiredGroup.class)
    @Valid
    private List<RegionDto> regions;
    private Map<AvatarSize, String> avatars;

    @NotNull(message = "Worker's auth enable flag must not be null")
    private boolean authEnabled;
    @Builder.Default
    private Boolean sendMail = true;
    private Boolean generatePassword;
    private String login;
    private String password;
}
