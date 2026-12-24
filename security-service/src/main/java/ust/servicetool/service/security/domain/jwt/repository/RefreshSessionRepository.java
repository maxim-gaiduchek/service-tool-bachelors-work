package ust.servicetool.service.security.domain.jwt.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import ust.servicetool.service.security.domain.jwt.RefreshSession;
import ust.servicetool.service.security.domain.jwt.RefreshSessionRevokeReason;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface RefreshSessionRepository extends JpaRepository<RefreshSession, Long> {

    List<RefreshSession> findAllByUserIdAndRevokedAtIsNull(Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select rs
            from RefreshSession rs
            where rs.id = :id
            """)
    Optional<RefreshSession> findByIdForUpdate(Long id);

    @Modifying
    @Query("""
        update RefreshSession rs
        set rs.revokedAt = :revokedAt,
            rs.revokeReason = :reason
        where rs.userId = :userId
          and rs.revokedAt is null
          and rs.expiresAt > :revokedAt
        """)
    int revokeAllActiveByUserId(Long userId, RefreshSessionRevokeReason reason, LocalDateTime revokedAt);
}
