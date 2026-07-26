package ust.servicetool.common.services.domain.search.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class BaseSearchResultDto {

    private Integer currentPage;
    private Integer totalPages;
    private Long totalMatches;
}
