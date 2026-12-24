package ust.servicetool.common.security.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.RequiredTypeException;
import lombok.experimental.UtilityClass;
import org.apache.commons.lang3.EnumUtils;
import ust.servicetool.common.security.authentication.JwtAuthentication;
import ust.servicetool.common.security.constant.JwtClaimsConstants;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.services.exception.AuthorizationException;
import ust.servicetool.common.services.exception.code.AccessExceptionCode;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@UtilityClass
public class JwtUtils {

    public JwtAuthentication generate(Claims claims) {
        var authentication = new JwtAuthentication();
        authentication.setUserId(getRequiredClaim(claims, JwtClaimsConstants.USER_ID_KEY, Long.class));
        authentication.setLogin(getRequiredClaim(claims, JwtClaimsConstants.USER_LOGIN_KEY, String.class));
        authentication.setRoles(getRoles(claims));
        return authentication;
    }

    private Set<Role> getRoles(Claims claims) {
        List<?> roles = getRequiredClaim(claims, JwtClaimsConstants.USER_ROLES_KEY, List.class);
        return roles.stream()
                .map(Objects::toString)
                .map(str -> EnumUtils.getEnumIgnoreCase(Role.class, str))
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    private <T> T getRequiredClaim(Claims claims, String claimName, Class<T> claimType) {
        try {
            return Optional.ofNullable(claims.get(claimName, claimType))
                    .orElseThrow(() -> new AuthorizationException(AccessExceptionCode.INVALID_TOKEN));
        } catch (RequiredTypeException e) {
            throw new AuthorizationException(AccessExceptionCode.INVALID_TOKEN);
        }
    }
}
