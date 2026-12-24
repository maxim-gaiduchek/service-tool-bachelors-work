package ust.servicetool.service.root.domain.location.repository;

import ust.servicetool.service.root.domain.location.Region;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RegionRepository extends JpaRepository<Region, Long> {

    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, Long id);

    List<Region> findAll(Specification<Region> specification);

    List<Region> findAll(Specification<Region> specification, Sort sort);
}
