package ust.servicetool.common.security.domain.user.utils;

import lombok.experimental.UtilityClass;
import org.apache.commons.lang3.StringUtils;

@UtilityClass
public class UserCredentialsUtils {

    public boolean areCredentialsNotFull(String login, String password, Boolean generatePassword) {
        return StringUtils.isBlank(login) ||
               !Boolean.TRUE.equals(generatePassword) && StringUtils.isBlank(password);
    }

    public boolean areCredentialsEmpty(String login, String password, Boolean generatePassword) {
        return StringUtils.isBlank(login) && !Boolean.TRUE.equals(generatePassword) && StringUtils.isBlank(password);
    }
}
