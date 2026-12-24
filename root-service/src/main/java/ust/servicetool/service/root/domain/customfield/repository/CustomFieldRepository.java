package ust.servicetool.service.root.domain.customfield.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ust.servicetool.service.root.domain.customfield.CustomField;
import ust.servicetool.service.root.domain.customfield.CustomFieldEntityType;

import java.util.Collection;
import java.util.List;

public interface CustomFieldRepository extends JpaRepository<CustomField, Long> {

    @EntityGraph(attributePaths = CustomField.Fields.visibleRoles)
    List<CustomField> findAllByEntityTypeAndEntityIdOrderBySortOrderAscIdAsc(CustomFieldEntityType entityType,
                                                                             Long entityId);

    @EntityGraph(attributePaths = CustomField.Fields.visibleRoles)
    List<CustomField> findAllByEntityTypeAndEntityIdInOrderBySortOrderAscIdAsc(CustomFieldEntityType entityType,
                                                                               Collection<Long> entityIds);

    @Query(value = "select 1 from pg_advisory_xact_lock(hashtextextended(:lockKey, 0))", nativeQuery = true)
    Integer lock(String lockKey);
}
