package ust.servicetool.common.services.utils;

import lombok.experimental.UtilityClass;
import org.springframework.http.ResponseCookie;

@UtilityClass
public class CookieUtils {

    public ResponseCookie createHttpOnlyCookie(String name, String value, int maxAge) {
        return ResponseCookie.from(name, value)
                .maxAge(maxAge)
                .secure(true)
                .httpOnly(true)
                .path("/")
                .sameSite("None")
                .build();
    }

    public ResponseCookie createDeletionCookie(String name) {
        return ResponseCookie.from(name)
                .maxAge(0)
                .secure(true)
                .httpOnly(true)
                .path("/")
                .sameSite("None")
                .build();
    }
}
