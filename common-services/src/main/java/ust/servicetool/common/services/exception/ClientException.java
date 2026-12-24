package ust.servicetool.common.services.exception;

import lombok.Getter;

@Getter
public class ClientException extends RuntimeException {

    private final String serviceName;
    private final int status;
    private final String errorBody;
    private final String errorCode;

    public ClientException(String serviceName, int status, String errorBody, String errorCode) {
        super("Service %s responded with status %d and error code %s".formatted(serviceName, status, errorCode));
        this.serviceName = serviceName;
        this.status = status;
        this.errorBody = errorBody;
        this.errorCode = errorCode;
    }
}
