package ust.servicetool.common.services.testutils;

import lombok.experimental.UtilityClass;
import org.apache.commons.lang3.RandomUtils;

import java.util.Arrays;
import java.util.HashSet;

@UtilityClass
public class GenerationUtils {

    public Long generateRandomPositiveLongNotIn(Long... excludeLongs) {
        var excludeLongsSet = new HashSet<>(Arrays.asList(excludeLongs));
        Long result;
        do {
            result = RandomUtils.secure().randomLong(1L, Long.MAX_VALUE);
        } while (excludeLongsSet.contains(result));
        return result;
    }
}
