package ust.servicetool.service.root.domain.avatar.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import ust.servicetool.service.root.domain.avatar.Avatar;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface AvatarRepository extends JpaRepository<Avatar, Long> {

    Optional<Avatar> findByUserId(Long userId);

    @EntityGraph(attributePaths = "items.document")
    List<Avatar> findAllByUserIdIn(Collection<Long> userIds);
}
