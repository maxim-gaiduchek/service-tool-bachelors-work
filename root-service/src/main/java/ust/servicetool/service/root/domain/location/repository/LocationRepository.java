package ust.servicetool.service.root.domain.location.repository;

import ust.servicetool.service.root.domain.location.Location;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.Optional;

public interface LocationRepository extends JpaRepository<Location, Long> {

    Page<Location> findAll(Specification<Location> specification, Pageable pageable);

    Optional<Location> findByNameAndRegionIdAndCompanyId(String name, Long regionId, Long companyId);

    Optional<Location> findByNameAndRegionIdAndCompanyIdAndIdNot(String name, Long regionId, Long companyId, Long id);

    boolean existsByCompanyIdAndRegionIdIn(Long companyId, Collection<Long> regionIds);
}
