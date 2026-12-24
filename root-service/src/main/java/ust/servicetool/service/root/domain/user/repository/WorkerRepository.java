package ust.servicetool.service.root.domain.user.repository;

import ust.servicetool.common.security.domain.Role;
import ust.servicetool.service.root.domain.user.Worker;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;

public interface WorkerRepository extends JpaRepository<Worker, Long> {

    Page<Worker> findAll(Specification<Worker> specification, Pageable pageable);

    @Query("""
            select w
            from Worker w
            join w.roles role
            join w.regions region
            where role = :role and region.id in (:regionIds) and w.deleted = false
            """)
    List<Worker> findAllByRolesContainsAndRegionsIdIn(Role role, Collection<Long> regionIds);
}
