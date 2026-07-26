package ust.servicetool.common.services.utils.function;

import lombok.experimental.UtilityClass;

import java.util.Arrays;

@UtilityClass
public class Predicates {

    public boolean all(Predicate... predicates) {
        return Arrays.stream(predicates).allMatch(Predicate::get);
    }

    public boolean any(Predicate... predicates) {
        return Arrays.stream(predicates).anyMatch(Predicate::get);
    }

    public boolean none(Predicate... predicates) {
        return Arrays.stream(predicates).noneMatch(Predicate::get);
    }
}
