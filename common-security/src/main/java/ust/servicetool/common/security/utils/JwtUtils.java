package ust.servicetool.common.security.utils;

import ust.servicetool.common.security.authentication.JwtAuthentication;
import ust.servicetool.common.security.constant.JwtClaimsConstants;
import ust.servicetool.common.security.domain.Role;
import io.jsonwebtoken.Claims;
import lombok.experimental.UtilityClass;
import org.apache.commons.lang3.EnumUtils;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@UtilityClass
public class JwtUtils {

    public JwtAuthentication generate(Claims claims) {
        var authentication = new JwtAuthentication();
        authentication.setUserId(claims.get(JwtClaimsConstants.USER_ID_KEY, Long.class));
        authentication.setLogin(claims.get(JwtClaimsConstants.USER_LOGIN_KEY, String.class));
        authentication.setRoles(getRoles(claims));
        return authentication;
    }

    private Set<Role> getRoles(Claims claims) {
        List<?> roles = claims.get(JwtClaimsConstants.USER_ROLES_KEY, List.class);
        return roles.stream()
                .map(Objects::toString)
                .map(str -> EnumUtils.getEnumIgnoreCase(Role.class, str))
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }
}
