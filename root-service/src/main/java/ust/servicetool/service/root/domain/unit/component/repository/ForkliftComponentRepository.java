package ust.servicetool.service.root.domain.unit.component.repository;

import ust.servicetool.service.root.domain.unit.component.ForkliftComponent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ForkliftComponentRepository extends JpaRepository<ForkliftComponent, Long> {

    Page<ForkliftComponent> findAll(Specification<ForkliftComponent> specification, Pageable pageable);
}
