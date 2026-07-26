package ust.servicetool.service.root.domain.request.repository;

import ust.servicetool.service.root.domain.request.ServiceRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceRequestRepository extends JpaRepository<ServiceRequest, Long> {

    Page<ServiceRequest> findAll(Specification<ServiceRequest> specification, Pageable pageable);
}
