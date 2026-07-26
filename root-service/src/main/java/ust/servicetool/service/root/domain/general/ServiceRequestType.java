package ust.servicetool.service.root.domain.general;

import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.domain.lang.LanguageCode;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@Table(name = "service_request_type")
@FieldNameConstants
public class ServiceRequestType extends BaseEntity {

    @Column(name = "names")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<LanguageCode, String> names;
    @Column(name = "descriptions")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<LanguageCode, String> descriptions;
    @Column(name = "deleted")
    private Boolean deleted;
    @Column(name = "is_emergency")
    private Boolean emergencyFlag;
}
