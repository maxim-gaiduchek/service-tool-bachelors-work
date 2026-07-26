package ust.servicetool.common.services.domain.search.dto;

import ust.servicetool.common.services.domain.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.springframework.data.domain.Sort;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class PaginationDto {

    @Builder.Default
    private Integer page = 1;
    @Builder.Default
    private Integer pageSize = 20;
    @Builder.Default
    private String sortBy = BaseEntity.Fields.createdAt;
    @Builder.Default
    private String sortDirection = Sort.Direction.DESC.name();
}
