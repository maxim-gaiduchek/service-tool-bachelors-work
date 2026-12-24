package ust.servicetool.service.root.domain.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.services.domain.dto.BaseInfoWithDeletedDto;
import ust.servicetool.service.root.domain.history.dto.BaseEntityHistoryDto;
import ust.servicetool.service.root.domain.user.Sex;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class WorkerHistoryDto implements BaseEntityHistoryDto {

    private Long id;
    private String firstName;
    private String lastName;
    private String middleName;
    private Sex sex;
    private String email;
    private String phone;
    private Boolean authEnabled;
    private Boolean deleted;
    private List<Role> roles;
    private List<BaseInfoWithDeletedDto> regions;
}
