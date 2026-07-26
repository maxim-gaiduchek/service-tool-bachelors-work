package ust.servicetool.service.root.domain.unit.exception.code;

import ust.servicetool.common.services.exception.code.ExceptionCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum UnitDocumentExceptionCode implements ExceptionCode {

    DOCUMENT_DOES_NOT_EXIST("ROOT-UNDC-001", "Unit document with id {} does not exist"),
    FILE_AND_LINK_ARE_NULL("ROOT-UNDC-002", "File and link are null"),
    FILE_UPLOAD_ERROR("ROOT-UNDC-003", "Error occurred while uploading unit document file"),
    ;

    private final String code;
    private final String description;
}
