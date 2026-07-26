package ust.servicetool.common.services.domain.error;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.catalina.User;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Getter
public enum ErrorParamEntityType {

    USER(User.class),

    VALUE(Object.class),
    ;

    @Getter
    private static final Map<Class<?>, ErrorParamEntityType> entityClassToEntityTypeMap;

    private final Class<?> entityClass;

    static {
        entityClassToEntityTypeMap = Arrays.stream(values())
                .collect(Collectors.toMap(ErrorParamEntityType::getEntityClass, Function.identity(),
                        (a, b) -> a, LinkedHashMap::new));
    }
}
