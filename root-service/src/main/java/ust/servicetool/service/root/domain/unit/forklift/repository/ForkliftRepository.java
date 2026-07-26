package ust.servicetool.service.root.domain.unit.forklift.repository;

import ust.servicetool.service.root.domain.unit.forklift.Forklift;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ForkliftRepository extends JpaRepository<Forklift, Long> {

    Page<Forklift> findAll(Specification<Forklift> specification, Pageable pageable);
}
