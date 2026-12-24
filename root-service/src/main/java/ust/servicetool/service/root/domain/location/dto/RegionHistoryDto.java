package ust.servicetool.service.root.domain.location.dto;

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
public class RegionHistoryDto implements BaseEntityHistoryDto {

    private Long id;
    private String name;
    private String description;
    private Boolean deleted;
}
