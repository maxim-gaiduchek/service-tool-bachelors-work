package ust.servicetool.service.root.domain.general.repository;

import ust.servicetool.service.root.domain.general.ServiceRequestStatus;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ServiceRequestStatusRepository extends JpaRepository<ServiceRequestStatus, Long> {

    List<ServiceRequestStatus> findAllByDeletedFalse();

    List<ServiceRequestStatus> findAll(Specification<ServiceRequestStatus> specification);

    ServiceRequestStatus getFirstByDefaultFlagTrue();

    ServiceRequestStatus getFirstByEmergencyFlagTrue();

    @Query(value = """
            select exists(
                select 1
                from service_request_status srs
                where srs.deleted = false
                  and srs.names ->> :languageCodeName = :name
            )
            """, nativeQuery = true)
    boolean existsByName(String name, String languageCodeName);

    @Query(value = """
            select exists(
                select 1
                from service_request_status srs
                where srs.deleted = false
                  and srs.id != :id
                  and srs.names ->> :languageCodeName = :name
            )
            """, nativeQuery = true)
    boolean existsByNameAndIdNot(String name, String languageCodeName, Long id);
}
