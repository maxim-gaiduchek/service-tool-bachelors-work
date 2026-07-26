package ust.servicetool.service.root.domain.general.repository;

import ust.servicetool.service.root.domain.general.ServiceRequestType;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ServiceRequestTypeRepository extends JpaRepository<ServiceRequestType, Long> {

    List<ServiceRequestType> findAllByDeletedFalse();

    List<ServiceRequestType> findAll(Specification<ServiceRequestType> specification);

    ServiceRequestType getFirstByEmergencyFlagTrue();

    @Query(value = """
            select exists(
                select 1
                from service_request_type srt
                where srt.deleted = false
                  and srt.names ->> :languageCodeName = :name
            )
            """, nativeQuery = true)
    boolean existsByName(String name, String languageCodeName);

    @Query(value = """
            select exists(
                select 1
                from service_request_type srt
                where srt.deleted = false
                  and srt.id != :id
                  and srt.names ->> :languageCodeName = :name
            )
            """, nativeQuery = true)
    boolean existsByNameAndIdNot(String name, String languageCodeName, Long id);
}
