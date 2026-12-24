package ust.servicetool.common.services.document.domain.exception.code;

import lombok.Getter;
import ust.servicetool.common.services.exception.code.ExceptionCode;

@Getter
public enum S3ExceptionCode implements ExceptionCode {

    FAIL_TO_PRESIGN_LINK_DOCUMENT("ROOT-S3-001", "Fail to load document"),
    FAIL_TO_DELETE_DOCUMENT("ROOT-S3-002", "Fail to delete document"),
    FAIL_TO_UPLOAD_DOCUMENT("ROOT-S3-003", "Fail to upload document"),
    FAIL_TO_START_MULTIPART_UPLOAD("ROOT-S3-004", "Fail to start multipart upload of document"),
    FAIL_TO_COMPLETE_MULTIPART_UPLOAD("ROOT-S3-005", "Fail to complete multipart upload of document"),
    FAIL_TO_ABORT_MULTIPART_UPLOAD("ROOT-S3-006", "Fail to abort multipart upload of document"),
    ;

    private final String code;
    private final String description;
    private final Class<?>[] paramTypes;

    S3ExceptionCode(String code, String description, Class<?>... paramTypes) {
        this.code = code;
        this.description = description;
        this.paramTypes = paramTypes;
    }
}
