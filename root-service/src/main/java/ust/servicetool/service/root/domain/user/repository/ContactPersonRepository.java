package ust.servicetool.service.root.domain.user.repository;

import ust.servicetool.service.root.domain.user.ContactPerson;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContactPersonRepository extends JpaRepository<ContactPerson, Long> {

    Page<ContactPerson> findAll(Specification<ContactPerson> specification, Pageable pageable);
}
