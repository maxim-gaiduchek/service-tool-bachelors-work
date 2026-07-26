package ust.servicetool.service.root.domain.company.dto;

import ust.servicetool.common.services.validation.group.CreateGroup;
import ust.servicetool.common.services.validation.group.IdRequiredGroup;
import ust.servicetool.common.services.validation.group.UpdateGroup;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class CompanyDto {

    @NotNull(message = "Company's id must not be null", groups = {IdRequiredGroup.class})
    private Long id;
    @NotBlank(message = "Company's name must not be empty", groups = {CreateGroup.class, UpdateGroup.class})
    private String name;
    private String description;
    @NotBlank(message = "Company's address must not be empty", groups = {CreateGroup.class, UpdateGroup.class})
    private String address;
    private Boolean deleted;
}
