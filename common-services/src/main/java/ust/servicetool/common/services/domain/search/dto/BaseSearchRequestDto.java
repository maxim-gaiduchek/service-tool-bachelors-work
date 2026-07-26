package ust.servicetool.common.services.domain.search.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class BaseSearchRequestDto extends PaginationDto {

    private List<Long> ids;
    private LocalDate createdAtMin;
    private LocalDate createdAtMax;
    private LocalDate updatedAtMin;
    private LocalDate updatedAtMax;
}
