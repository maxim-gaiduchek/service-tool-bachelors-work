package ust.servicetool.common.services.utils;

import lombok.experimental.UtilityClass;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Collectors;

@UtilityClass
public class CustomStringUtils {

    public final String COMMA = ",";

    public String camelCaseToNormal(String str) {
        if (StringUtils.isBlank(str)) {
            return str;
        }
        return Arrays.stream(str.split("(?=[A-Z])"))
                .filter(s -> !s.isEmpty())
                .map(s -> s.length() == 1 ? s.toUpperCase()
                        : s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase())
                .collect(Collectors.joining(" "));
    }

    public String camelCaseToSnakeUpperCase(String str) {
        if (StringUtils.isBlank(str)) {
            return str;
        }
        return str
                .replaceAll("([a-z\\d])([A-Z])", "$1_$2")
                .replaceAll("([A-Z]+)([A-Z][a-z])", "$1_$2")
                .toUpperCase();
    }

    public String joinNonNull(String delimiter, String... strings) {
        return Arrays.stream(strings)
                .filter(Objects::nonNull)
                .collect(Collectors.joining(delimiter));
    }

    public String joinNonBlank(String delimiter, String... strings) {
        return Arrays.stream(strings)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.joining(delimiter));
    }
}
