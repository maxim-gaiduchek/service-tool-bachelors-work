package ust.servicetool.common.security.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.Test;
import ust.servicetool.common.security.constant.JwtClaimsConstants;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.services.exception.AuthorizationException;
import ust.servicetool.common.services.exception.code.AccessExceptionCode;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtUtilsTest {

    private static final Long USER_ID = 7L;
    private static final String LOGIN = "test-login";

    @Test
    void generate_shouldBuildAuthentication_whenAllClaimsArePresent() {
        var claims = createClaims(USER_ID, LOGIN, List.of(Role.ROLE_ADMIN.name(), Role.ROLE_SERVICE_MANAGER.name()));

        var result = JwtUtils.generate(claims);

        assertThat(result.getUserId()).isEqualTo(USER_ID);
        assertThat(result.getLogin()).isEqualTo(LOGIN);
        assertThat(result.getRoles()).containsExactlyInAnyOrder(Role.ROLE_ADMIN, Role.ROLE_SERVICE_MANAGER);
    }

    @Test
    void generate_shouldIgnoreUnknownRoles_whenRolesClaimContainsThem() {
        var claims = createClaims(USER_ID, LOGIN, List.of("ROLE_UNKNOWN", Role.ROLE_ADMIN.name()));

        var result = JwtUtils.generate(claims);

        assertThat(result.getRoles()).containsExactly(Role.ROLE_ADMIN);
    }

    @Test
    void generate_shouldReturnEmptyRoles_whenRolesClaimIsEmpty() {
        var claims = createClaims(USER_ID, LOGIN, List.of());

        var result = JwtUtils.generate(claims);

        assertThat(result.getRoles()).isEmpty();
    }

    @Test
    void generate_shouldThrowInvalidToken_whenRolesClaimIsMissing() {
        var claims = createClaims(USER_ID, LOGIN, null);

        assertThatThrownBy(() -> JwtUtils.generate(claims))
                .isInstanceOf(AuthorizationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", AccessExceptionCode.INVALID_TOKEN);
    }

    @Test
    void generate_shouldThrowInvalidToken_whenRolesClaimHasWrongType() {
        var claims = Jwts.claims()
                .add(createClaims(USER_ID, LOGIN, null))
                .add(JwtClaimsConstants.USER_ROLES_KEY, Role.ROLE_ADMIN.name())
                .build();

        assertThatThrownBy(() -> JwtUtils.generate(claims))
                .isInstanceOf(AuthorizationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", AccessExceptionCode.INVALID_TOKEN);
    }

    @Test
    void generate_shouldThrowInvalidToken_whenUserIdClaimIsMissing() {
        var claims = createClaims(null, LOGIN, List.of(Role.ROLE_ADMIN.name()));

        assertThatThrownBy(() -> JwtUtils.generate(claims))
                .isInstanceOf(AuthorizationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", AccessExceptionCode.INVALID_TOKEN);
    }

    @Test
    void generate_shouldThrowInvalidToken_whenLoginClaimIsMissing() {
        var claims = createClaims(USER_ID, null, List.of(Role.ROLE_ADMIN.name()));

        assertThatThrownBy(() -> JwtUtils.generate(claims))
                .isInstanceOf(AuthorizationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", AccessExceptionCode.INVALID_TOKEN);
    }

    private Claims createClaims(Long userId, String login, List<String> roles) {
        var claims = Jwts.claims();
        if (userId != null) {
            claims.add(JwtClaimsConstants.USER_ID_KEY, userId);
        }
        if (login != null) {
            claims.add(JwtClaimsConstants.USER_LOGIN_KEY, login);
        }
        if (roles != null) {
            claims.add(JwtClaimsConstants.USER_ROLES_KEY, roles);
        }
        return claims.build();
    }
}
