package ust.servicetool.service.root.domain.location.exception.code;

import lombok.Getter;
import ust.servicetool.common.services.exception.code.ExceptionCode;
import ust.servicetool.service.root.domain.company.Company;
import ust.servicetool.service.root.domain.location.Location;
import ust.servicetool.service.root.domain.location.Region;

@Getter
public enum LocationExceptionCode implements ExceptionCode {

    LOCATION_DOES_NOT_EXIST("ROOT-LOC-001", "Location with id {} does not exist",
            Long.class),

    LOCATION_WITH_NAME_ALREADY_EXISTS("ROOT-LOC-002", "Location with name '{}' for region {} in company {} already exists",
            String.class, Region.class, Company.class),

    LOCATION_IS_NOT_IN_COMPANY("ROOT-LOC-003", "Location {} is not in company {}",
            Location.class, Company.class),
    ;

    private final String code;
    private final String description;
    private final Class<?>[] paramTypes;

    LocationExceptionCode(String code, String description, Class<?>... paramTypes) {
        this.code = code;
        this.description = description;
        this.paramTypes = paramTypes;
    }
}
