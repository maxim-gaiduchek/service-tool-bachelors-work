package ust.servicetool.service.root.domain.customfield.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import ust.servicetool.common.security.domain.Role;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
@FieldNameConstants
public class CustomFieldHistoryDto {

    private Long id;
    private String key;
    private String value;
    private List<Role> visibleRoles;
}
