package ust.servicetool.common.services.exception.code;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum PersistenceExceptionCode implements ExceptionCode {

    DATA_INTEGRITY_VIOLATION("API-DB-001", "Data integrity violation"),
    CONCURRENT_MODIFICATION("API-DB-002", "Data was modified concurrently"),
    REFERENCED_ENTITY_DOES_NOT_EXIST("API-DB-003", "Referenced entity does not exist"),
    ;

    private final String code;
    private final String description;
}
