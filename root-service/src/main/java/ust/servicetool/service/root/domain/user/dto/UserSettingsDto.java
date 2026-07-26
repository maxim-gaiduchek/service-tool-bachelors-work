package ust.servicetool.service.root.domain.user.dto;

import ust.servicetool.common.services.validation.annotation.Email;
import ust.servicetool.common.services.validation.annotation.Phone;
import jakarta.validation.constraints.NotBlank;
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
public class UserSettingsDto {

    @NotBlank(message = "User's first name must not be empty")
    private String firstName;
    @NotBlank(message = "User's last name must not be empty")
    private String lastName;
    private String middleName;
    @NotBlank(message = "User's email must not be empty")
    @Email(message = "User's email format is invalid")
    private String email;
    @NotBlank(message = "User's phone must not be empty")
    @Phone(message = "User's phone format is invalid")
    private String phone;
}
