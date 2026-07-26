package ust.servicetool.common.services.document.domain.exception.code;

import ust.servicetool.common.services.exception.code.ExceptionCode;
import lombok.Getter;

@Getter
public enum MinioExceptionCode implements ExceptionCode {

    FAIL_TO_PRESIGN_LINK_DOCUMENT("ROOT-FST-001", "Fail to load document"),
    FAIL_TO_UPLOAD_DOCUMENT("ROOT-FST-001", "Fail to load document"),
    FAIL_TO_DELETE_DOCUMENT("ROOT-FST-002", "Fail to delete document"),
    ;

    private final String code;
    private final String description;
    private final Class<?>[] paramTypes;

    MinioExceptionCode(String code, String description, Class<?>... paramTypes) {
        this.code = code;
        this.description = description;
        this.paramTypes = paramTypes;
    }
}
