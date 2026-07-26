package ust.servicetool.service.root.domain.history.repository;

import ust.servicetool.service.root.domain.history.History;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HistoryRepository extends JpaRepository<History, Long> {

    Page<History> findAll(Specification<History> pageable, Pageable sort);
}
