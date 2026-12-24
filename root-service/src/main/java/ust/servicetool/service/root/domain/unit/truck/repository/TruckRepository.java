package ust.servicetool.service.root.domain.unit.truck.repository;

import ust.servicetool.service.root.domain.unit.truck.Truck;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TruckRepository extends JpaRepository<Truck, Long> {

    @EntityGraph(attributePaths = {"model.manufacturer", "equipmentType", "location.region", "location.company",
            "contract.company"})
    Page<Truck> findAll(Specification<Truck> specification, Pageable pageable);
}
