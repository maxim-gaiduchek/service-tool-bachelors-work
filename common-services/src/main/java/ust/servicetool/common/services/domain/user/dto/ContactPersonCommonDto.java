package ust.servicetool.common.services.domain.user.dto;

import ust.servicetool.common.services.domain.dto.BaseInfoDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
public class ContactPersonCommonDto extends UserBaseInfoCommonDto {

    private BaseInfoDto company;
}
