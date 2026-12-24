package ust.servicetool.service.root.domain.customfield.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ust.servicetool.common.security.domain.Role;

import java.util.Set;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class CustomFieldDto {

    private Long id;
    @NotBlank(message = "Custom field's key must not be empty")
    @Size(max = 255, message = "Custom field's key must not be longer than 255 characters")
    private String key;
    @NotBlank(message = "Custom field's value must not be empty")
    @Size(max = 1023, message = "Custom field's value must not be longer than 1023 characters")
    private String value;
    @NotEmpty(message = "Custom field's visible roles must not be empty")
    private Set<@NotNull(message = "Custom field's visible role must not be null") Role> visibleRoles;
}
