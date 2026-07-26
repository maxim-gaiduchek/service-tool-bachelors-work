package ust.servicetool.common.security.utils;

import ust.servicetool.common.services.exception.AccessException;
import ust.servicetool.common.services.exception.code.AccessExceptionCode;
import ust.servicetool.common.services.utils.function.Predicate;
import lombok.experimental.UtilityClass;

import java.util.Arrays;

@UtilityClass
public class AccessUtils {

    public void allValidOrThrow(Predicate... predicates) {
        if (Arrays.stream(predicates).anyMatch(predicate -> !predicate.get())) {
            throw new AccessException(AccessExceptionCode.ACCESS_DENIED);
        }
    }

    public void anyValidOrThrow(Predicate... predicates) {
        if (Arrays.stream(predicates).noneMatch(Predicate::get)) {
            throw new AccessException(AccessExceptionCode.ACCESS_DENIED);
        }
    }
}
