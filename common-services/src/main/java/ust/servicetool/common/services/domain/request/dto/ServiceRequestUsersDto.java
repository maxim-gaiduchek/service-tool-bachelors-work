package ust.servicetool.common.services.domain.request.dto;

import ust.servicetool.common.services.domain.user.dto.ContactPersonCommonDto;
import ust.servicetool.common.services.domain.user.dto.UserBaseInfoCommonDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class ServiceRequestUsersDto {

    private ServiceRequestCommonDto serviceRequest;
    private ContactPersonCommonDto createdByContactPerson;
    private List<UserBaseInfoCommonDto> serviceCoordinators;
    private boolean closed;
}
