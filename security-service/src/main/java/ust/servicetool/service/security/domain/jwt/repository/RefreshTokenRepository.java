package ust.servicetool.service.security.domain.jwt.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import ust.servicetool.service.security.domain.jwt.RefreshToken;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByTokenHash(String tokenHash);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select rt
            from RefreshToken rt
            where rt.tokenHash = :tokenHash
            """)
    Optional<RefreshToken> findByTokenHashForUpdate(String tokenHash);

    @Query("""
            select rt.session.id
            from RefreshToken rt
            where rt.tokenHash = :tokenHash
            """)
    Optional<Long> findSessionIdByTokenHash(String tokenHash);
}
