package ust.servicetool.service.root.domain.unit.truck.exception.code;

import ust.servicetool.common.services.exception.code.ExceptionCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum TruckExceptionCode implements ExceptionCode {

    TRUCK_DOES_NOT_EXIST("ROOT-TRCK-001", "Truck with id {} does not exist"),
    ATTACHMENT_IS_ALREADY_USED("ROOT-TRCK-002", "Attachment {} is already attached to truck {}"),
    ;

    private final String code;
    private final String description;
}
