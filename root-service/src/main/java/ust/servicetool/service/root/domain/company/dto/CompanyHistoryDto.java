package ust.servicetool.service.root.domain.company.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import ust.servicetool.service.root.domain.history.dto.BaseEntityHistoryDto;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class CompanyHistoryDto implements BaseEntityHistoryDto {

    private Long id;
    private String name;
    private String description;
    private String address;
    private String registrationNumber;
    private Boolean deleted;
}
