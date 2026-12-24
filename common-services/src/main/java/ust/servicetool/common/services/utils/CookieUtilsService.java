package ust.servicetool.common.services.utils;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CookieUtilsService {

    private static final String DEFAULT_PATH = "/";

    @Value("${jwt.cookie.secure:true}")
    private boolean secure;

    public ResponseCookie createHttpOnlyCookie(String name, String value, int maxAge) {
        return createHttpOnlyCookie(name, value, maxAge, DEFAULT_PATH);
    }

    public ResponseCookie createHttpOnlyCookie(String name, String value, int maxAge, String path) {
        return ResponseCookie.from(name, value)
                .maxAge(maxAge)
                .secure(secure)
                .httpOnly(true)
                .path(path)
                .sameSite("Lax")
                .build();
    }

    public ResponseCookie createDeletionCookie(String name) {
        return createDeletionCookie(name, DEFAULT_PATH);
    }

    public ResponseCookie createDeletionCookie(String name, String path) {
        return createHttpOnlyCookie(name, "", 0, path);
    }
}
