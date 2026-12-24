package ust.servicetool.service.root.domain.request.repository;

import ust.servicetool.service.root.domain.request.ServiceRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServiceRequestRepository extends JpaRepository<ServiceRequest, Long> {

    @EntityGraph(attributePaths = {"requestType", "requestStatus", "createdByContactPerson.company"})
    Page<ServiceRequest> findAll(Specification<ServiceRequest> specification, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"requestType", "requestStatus", "createdByContactPerson.company"})
    List<ServiceRequest> findAllById(Iterable<Long> ids);
}
