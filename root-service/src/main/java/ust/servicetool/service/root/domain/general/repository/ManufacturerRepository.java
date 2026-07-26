package ust.servicetool.service.root.domain.general.repository;

import ust.servicetool.service.root.domain.general.Manufacturer;
import ust.servicetool.service.root.domain.unit.UnitType;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ManufacturerRepository extends JpaRepository<Manufacturer, Long> {

    List<Manufacturer> findAllByDeletedFalse();

    List<Manufacturer> findAll(Specification<Manufacturer> specification);

    boolean existsByNameAndUnitType(String name, UnitType unitType);

    boolean existsByNameAndUnitTypeAndIdNot(String name, UnitType unitType, Long id);
}
