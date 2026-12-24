package ust.servicetool.service.security.domain.recovery.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import ust.servicetool.service.security.domain.recovery.PasswordRecoveryToken;

import java.time.ZonedDateTime;
import java.util.Optional;

public interface PasswordRecoveryTokenRepository extends JpaRepository<PasswordRecoveryToken, Long> {
    @Query("""
            select prt
            from PasswordRecoveryToken prt
            where prt.tokenHash = :tokenHash
              and prt.used = false
              and CURRENT_TIMESTAMP < prt.expiresAt
            """)
    Optional<PasswordRecoveryToken> findActiveByTokenHash(String tokenHash);

    @Query("""
            select exists (select 1
                           from PasswordRecoveryToken prt
                           where prt.tokenHash = :tokenHash
                             and prt.used = false
                             and CURRENT_TIMESTAMP < prt.expiresAt)
            """)
    boolean existsActiveByTokenHash(String tokenHash);

    @Query("""
            select exists (select 1
                           from PasswordRecoveryToken prt
                           where prt.userAuth.id = :userAuthId
                             and prt.used = false
                             and CURRENT_TIMESTAMP < prt.expiresAt
                             and prt.createdAt > :createdAfter)
            """)
    boolean existsActiveByUserAuthIdAndCreatedAtAfter(Long userAuthId, ZonedDateTime createdAfter);

    @Modifying
    @Query("""
            update PasswordRecoveryToken prt
            set prt.used = true
            where prt.userAuth.id = :userAuthId
              and prt.used = false
              and CURRENT_TIMESTAMP < prt.expiresAt
            """)
    void invalidateActiveByUserAuthId(Long userAuthId);
}
