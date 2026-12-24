package ust.servicetool.service.security.domain.registration.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import ust.servicetool.service.security.domain.registration.UserRegistrationToken;

import java.util.Optional;

public interface UserRegistrationTokenRepository extends JpaRepository<UserRegistrationToken, Long> {
    @Query("""
            select urt
            from UserRegistrationToken urt
            where urt.tokenHash = :tokenHash
              and urt.used = false
              and CURRENT_TIMESTAMP < urt.expiresAt
            """)
    Optional<UserRegistrationToken> findActiveByTokenHash(String tokenHash);

    @Query("""
            select exists (select 1
                           from UserRegistrationToken urt
                           where urt.tokenHash = :tokenHash
                             and urt.used = false
                             and CURRENT_TIMESTAMP < urt.expiresAt)
            """)
    boolean existsActiveByTokenHash(String tokenHash);

    @Modifying
    @Query("""
            update UserRegistrationToken urt
            set urt.used = true
            where urt.userAuth.id = :userAuthId
              and urt.used = false
              and CURRENT_TIMESTAMP < urt.expiresAt
            """)
    void invalidateActiveByUserAuthId(Long userAuthId);
}
