package ust.servicetool.service.root.domain.general;

import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.domain.lang.LanguageCode;
import ust.servicetool.service.root.domain.unit.UnitType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.Map;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
@Entity
@Table(name = "equipment_type")
@FieldNameConstants
public class EquipmentType extends BaseEntity {

    @Column(name = "names")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<LanguageCode, String> names;
    @Column(name = "unit_type")
    @Enumerated(EnumType.STRING)
    private UnitType unitType;
    @Column(name = "descriptions")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<LanguageCode, String> descriptions;
    @Column(name = "deleted")
    private Boolean deleted;
}
