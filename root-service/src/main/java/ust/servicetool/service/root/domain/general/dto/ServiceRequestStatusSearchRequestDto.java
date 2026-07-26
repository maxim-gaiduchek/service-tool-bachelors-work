package ust.servicetool.service.root.domain.general.dto;

import ust.servicetool.common.services.domain.search.dto.BaseSearchRequestDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class ServiceRequestStatusSearchRequestDto extends BaseSearchRequestDto {

    @Builder.Default
    private Boolean deleted = false;
}
