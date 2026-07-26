package ust.servicetool.service.root.domain.location.dto;

import ust.servicetool.common.services.domain.search.dto.BaseSearchRequestDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class LocationSearchRequestDto extends BaseSearchRequestDto {

    private String name;
    private String address;
    @Builder.Default
    private Boolean deleted = false;
    private List<Long> regionIds;
    private List<Long> companyIds;
}
