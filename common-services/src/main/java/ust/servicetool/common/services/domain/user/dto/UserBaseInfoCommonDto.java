package ust.servicetool.common.services.domain.user.dto;

import ust.servicetool.common.services.validation.group.IdRequiredGroup;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.Map;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class UserBaseInfoCommonDto {

    @NotNull(message = "User's id must not be null", groups = {IdRequiredGroup.class})
    private Long id;
    private String firstName;
    private String lastName;
    private String middleName;
    private Map<String, String> avatars;
    private Boolean deleted;
}
