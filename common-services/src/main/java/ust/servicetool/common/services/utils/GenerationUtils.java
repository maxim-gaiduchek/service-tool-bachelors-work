package ust.servicetool.common.services.utils;

import lombok.experimental.UtilityClass;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.RandomUtils;

import java.util.Date;

@UtilityClass
public class GenerationUtils {

    private final char[] NUM_ALPHA_CHARS = {
            '0', '1', '2', '3', '4', '5', '6', '7', '8', '9',
            'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K', 'L', 'M', 'N', 'O', 'P', 'Q', 'R', 'S', 'T', 'U', 'V', 'W', 'X', 'Y', 'Z',
            'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q', 'r', 's', 't', 'u', 'v', 'w', 'x', 'y', 'z'
    };
    private final int USER_PASSWORD_LENGTH = 12;

    public long generateRandomNumber(int numberOfDigits) {
        if (numberOfDigits <= 0 || numberOfDigits > 18) {
            return 0;
        }
        int min = (int) Math.pow(10, numberOfDigits - 1);
        int max = (int) Math.pow(10, numberOfDigits);
        return RandomUtils.secureStrong().randomLong(min, max);
    }

    public String generateUserPassword() {
        return RandomStringUtils.secureStrong().next(USER_PASSWORD_LENGTH, NUM_ALPHA_CHARS);
    }

    public String generateToken(int length) {
        return RandomStringUtils.secureStrong().next(length, NUM_ALPHA_CHARS);
    }

    public String generateRandomFolderName() {
        return Long.toString(new Date().getTime());
    }
}
