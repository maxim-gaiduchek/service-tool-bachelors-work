package ust.servicetool.service.root.domain.avatar.repository;

import ust.servicetool.service.root.domain.avatar.Avatar;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AvatarRepository extends JpaRepository<Avatar, Long> {

    Optional<Avatar> findByUserId(Long userId);
}
