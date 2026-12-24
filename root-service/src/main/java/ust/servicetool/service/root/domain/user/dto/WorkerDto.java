package ust.servicetool.service.root.domain.user.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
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
import ust.servicetool.service.root.domain.location.dto.RegionDto;
import ust.servicetool.service.root.domain.user.Sex;

import java.util.List;
import java.util.Map;
import java.util.Set;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class WorkerDto {

    @NotNull(message = "Worker's id must not be null", groups = {IdRequiredGroup.class})
    private Long id;
    @NotBlank(message = "Worker's first name must not be empty", groups = {CreateGroup.class, UpdateGroup.class})
    private String firstName;
    @NotBlank(message = "Worker's last name must not be empty", groups = {CreateGroup.class, UpdateGroup.class})
    private String lastName;
    private String middleName;
    @NotNull(message = "Workers's sex must not be null", groups = {CreateGroup.class, UpdateGroup.class})
    private Sex sex;
    @NotBlank(message = "Worker's email must not be empty", groups = {CreateGroup.class, UpdateGroup.class})
    @Email(message = "Worker's email pattern is invalid", groups = {CreateGroup.class, UpdateGroup.class})
    private String email;
    @NotBlank(message = "Worker's phone must not be empty", groups = {CreateGroup.class, UpdateGroup.class})
    @Phone(message = "Worker's phone pattern is invalid", groups = {CreateGroup.class, UpdateGroup.class})
    private String phone;
    @NotEmpty(message = "Worker's roles must not be empty", groups = {CreateGroup.class, UpdateGroup.class})
    private Set<Role> roles;
    @NotEmpty(message = "Worker's regions must not be empty", groups = {CreateGroup.class, UpdateGroup.class})
    @ConvertGroup(from = CreateGroup.class, to = IdRequiredGroup.class)
    @ConvertGroup(from = UpdateGroup.class, to = IdRequiredGroup.class)
    @Valid
    private List<RegionDto> regions;
    private Map<AvatarSize, String> avatars;
    private Boolean deleted;

    private UserCredentialsDto credentials;
}
