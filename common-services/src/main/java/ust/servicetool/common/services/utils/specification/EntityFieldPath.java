package ust.servicetool.common.services.utils.specification;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EntityFieldPath {

    private static final String STRING_NAME_PATH_SEPARATOR = ".";

    private String[] joinNames;
    private String getName;

    public static EntityFieldPath buildGet(String name) {
        return new EntityFieldPath(new String[]{}, name);
    }

    public static EntityFieldPath buildJoinAndGet(String firstName, String... names) {
        var concatNames = Stream.concat(Stream.of(firstName), Arrays.stream(names))
                .filter(Objects::nonNull)
                .toList();
        var joinNames = concatNames.stream()
                .limit(concatNames.size() - 1L)
                .toList();
        var getName = concatNames.getLast();
        return new EntityFieldPath(joinNames.toArray(String[]::new), getName);
    }

    public static EntityFieldPath buildJoin(String firstJoinName, String... joinNames) {
        var concatJoinNames = Stream.concat(Stream.of(firstJoinName), Arrays.stream(joinNames))
                .filter(Objects::nonNull)
                .toArray(String[]::new);
        return new EntityFieldPath(concatJoinNames, null);
    }

    public String toStringPath() {
        return toStringPath(STRING_NAME_PATH_SEPARATOR);
    }

    public String toStringPath(String separator) {
        return Stream.concat(Arrays.stream(joinNames), Stream.of(getName))
                .filter(Objects::nonNull)
                .collect(Collectors.joining(separator));
    }
}
