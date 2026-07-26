package ust.servicetool.service.root.domain.user.dto;

import ust.servicetool.common.services.domain.search.dto.BaseSearchResultDto;
import lombok.AllArgsConstructor;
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
public class ContactPersonSearchResultDto extends BaseSearchResultDto {

    private List<ContactPersonDto> contactPeople;
}
