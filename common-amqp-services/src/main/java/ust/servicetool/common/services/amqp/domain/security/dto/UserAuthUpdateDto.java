package ust.servicetool.common.services.amqp.domain.security.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class UserAuthUpdateDto {

    private Long userId;
    private Boolean authEnabled;
}
