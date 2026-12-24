package ust.servicetool.service.root.domain.general.repository;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import ust.servicetool.service.root.domain.general.Model;

import java.util.List;

public interface ModelRepository extends JpaRepository<Model, Long> {

    List<Model> findAllByDeletedFalse();

    List<Model> findAll(Specification<Model> specification);

    boolean existsByNameIgnoreCaseAndManufacturerId(String name, Long manufacturerId);

    boolean existsByNameIgnoreCaseAndManufacturerIdAndIdNot(String name, Long manufacturerId, Long id);
}
