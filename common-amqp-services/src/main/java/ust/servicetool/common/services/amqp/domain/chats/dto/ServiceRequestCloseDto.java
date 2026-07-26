package ust.servicetool.common.services.amqp.domain.chats.dto;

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
public class ServiceRequestCloseDto {

    private Long serviceRequestId;
    private boolean closed;
}
