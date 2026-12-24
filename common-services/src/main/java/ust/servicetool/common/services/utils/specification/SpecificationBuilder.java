package ust.servicetool.common.services.utils.specification;

public class SpecificationBuilder<T> extends PredicateSpecificationBuilder<T, SpecificationBuilder<T>> {

    public static <T> SpecificationBuilder<T> where() {
        return new SpecificationBuilder<>();
    }

    @Override
    protected SpecificationBuilder<T> self() {
        return this;
    }
}
