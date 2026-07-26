package ust.servicetool.common.services.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public class ClientException extends RuntimeException {

    private final String errorBody;
    private final int status;
}
