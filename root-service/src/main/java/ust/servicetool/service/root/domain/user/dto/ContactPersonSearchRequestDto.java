package ust.servicetool.service.root.domain.user.dto;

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
public class ContactPersonSearchRequestDto extends UserSearchRequestDto {

    private List<Long> companyIds;
    private List<Long> locationIds;
}
