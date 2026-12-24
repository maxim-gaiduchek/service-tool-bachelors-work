package ust.servicetool.service.security.domain.auth.repository;

import ust.servicetool.service.security.domain.auth.UserAuth;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserAuthRepository extends JpaRepository<UserAuth, Long> {

    Optional<UserAuth> findByUserId(Long userId);

    Optional<UserAuth> findByUserIdAndAuthEnabledTrue(Long userId);

    Optional<UserAuth> findByLoginAndAuthEnabledTrue(String login);

    Optional<UserAuth> findByEmailAndAuthEnabledTrue(String email);

    boolean existsByLogin(String login);

    boolean existsByLoginAndUserIdNot(String login, Long userId);

    boolean existsByEmail(String email);

    boolean existsByEmailAndUserIdNot(String email, Long userId);
}
