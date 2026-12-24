package ust.servicetool.common.services.exception.handler;

import ust.servicetool.common.services.exception.AbstractException;
import ust.servicetool.common.services.exception.AccessException;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.StateConflictException;
import ust.servicetool.common.services.exception.ValidationException;
import lombok.experimental.UtilityClass;
import org.springframework.http.HttpStatus;

@UtilityClass
public class ExceptionStatusResolver {

    public HttpStatus resolveStatus(AbstractException exception) {
        return switch (exception) {
            case ValidationException ignored -> HttpStatus.BAD_REQUEST;
            case AccessException ignored -> HttpStatus.FORBIDDEN;
            case EntityNotFoundException ignored -> HttpStatus.NOT_FOUND;
            case StateConflictException ignored -> HttpStatus.CONFLICT;
            default -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
    }
}
