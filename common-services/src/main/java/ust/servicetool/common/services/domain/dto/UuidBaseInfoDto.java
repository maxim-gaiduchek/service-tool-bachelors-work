package ust.servicetool.common.services.domain.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import ust.servicetool.common.services.validation.group.IdRequiredGroup;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class UuidBaseInfoDto {

    @NotNull(message = "Id must not be null", groups = {IdRequiredGroup.class})
    private UUID id;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String name;
}
