package ust.servicetool.service.root.domain.general.repository;

import ust.servicetool.service.root.domain.general.EquipmentType;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface EquipmentTypeRepository extends JpaRepository<EquipmentType, Long> {

    List<EquipmentType> findAllByDeletedFalse();

    List<EquipmentType> findAll(Specification<EquipmentType> specification);

    @Query(value = """
            select exists(
                select 1
                from equipment_type et
                where et.unit_type = :unitTypeName
                  and et.deleted = false
                  and et.names ->> :languageCodeName = :name
            )
            """, nativeQuery = true)
    boolean existsByNameAndUnitType(String name, String languageCodeName, String unitTypeName);

    @Query(value = """
            select exists(
                select 1
                from equipment_type et
                where et.unit_type = :unitTypeName
                  and et.deleted = false
                  and et.id != :id
                  and et.names ->> :languageCodeName = :name
            )
            """, nativeQuery = true)
    boolean existsByNameAndUnitTypeAndIdNot(String name, String languageCodeName, String unitTypeName, Long id);
}
