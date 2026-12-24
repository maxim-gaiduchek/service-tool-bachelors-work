package ust.servicetool.service.root.domain.company.dto;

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
public class CompanySearchRequestDto extends BaseSearchRequestDto {

    private String name;
    private String address;
    private String registrationNumber;
    @Builder.Default
    private Boolean deleted = false;
}
