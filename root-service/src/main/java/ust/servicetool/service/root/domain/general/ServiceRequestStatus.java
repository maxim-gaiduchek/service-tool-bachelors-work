package ust.servicetool.service.root.domain.general;

import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.domain.lang.LanguageCode;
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
@Table(name = "service_request_status")
@FieldNameConstants
public class ServiceRequestStatus extends BaseEntity {

    @Column(name = "names")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<LanguageCode, String> names;
    @Enumerated(EnumType.STRING)
    @Column(name = "status_group")
    private ServiceRequestStatusGroup statusGroup;
    @Column(name = "descriptions")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<LanguageCode, String> descriptions;
    @Column(name = "deleted")
    private Boolean deleted;
    @Column(name = "is_default")
    private Boolean defaultFlag;
    @Column(name = "is_emergency")
    private Boolean emergencyFlag;
}
