package ust.servicetool.service.root.domain.unit.repository;

import ust.servicetool.service.root.domain.unit.Unit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UnitRepository extends JpaRepository<Unit, Long> {

    List<Unit> findAllByContractId(Long contractId);

    Page<Unit> findAll(Specification<Unit> specification, Pageable pageable);

    boolean existsBySerialNumber(String serialNumber);

    boolean existsBySerialNumberAndIdNot(String serialNumber, Long id);
}
