package ust.servicetool.common.services.utils.specification;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SpecificationBuilder<T> extends AbstractSpecificationBuilder<T, SpecificationBuilder<T>> {

    public static <T> SpecificationBuilder<T> where() {
        return new SpecificationBuilder<>();
    }

    @Override
    protected SpecificationBuilder<T> self() {
        return this;
    }
}
