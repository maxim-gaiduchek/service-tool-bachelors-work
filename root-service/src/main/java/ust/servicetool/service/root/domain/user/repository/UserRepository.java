package ust.servicetool.service.root.domain.user.repository;

import ust.servicetool.service.root.domain.user.User;
import ust.servicetool.common.security.domain.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    @Query("""
            select u
            from User u
                join u.roles r
            where u.id = :id
              and r = :role
            """)
    Optional<User> findByIdAndRole(Long id, Role role);
}
