package ust.servicetool.common.security.constant;

public interface PasswordConstants {

    int MIN_PASSWORD_LENGTH = 8;
    String MIN_PASSWORD_LENGTH_MESSAGE = "Password must contain at least {min} characters";

    String PASSWORD_REGEX = "^\\P{Cntrl}{0,254}$";
    String PASSWORD_REGEX_MESSAGE = "Password must not contain control characters and must be at most 254 characters long";
}
