package ust.servicetool.service.root.domain.unit.attachment.repository;

import ust.servicetool.service.root.domain.unit.attachment.Attachment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttachmentRepository extends JpaRepository<Attachment, Long> {

    @EntityGraph(attributePaths = {"model.manufacturer", "equipmentType", "location.region", "location.company",
            "contract.company", "truck.model"})
    Page<Attachment> findAll(Specification<Attachment> specification, Pageable pageable);
}
