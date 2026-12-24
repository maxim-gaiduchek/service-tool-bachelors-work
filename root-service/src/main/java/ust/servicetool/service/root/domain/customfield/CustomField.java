package ust.servicetool.service.root.domain.customfield;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import lombok.experimental.SuperBuilder;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.services.domain.BaseEntity;

import java.util.HashSet;
import java.util.Set;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
@Entity
@Table(name = "custom_field")
@FieldNameConstants
public class CustomField extends BaseEntity {

    @Column(name = "key")
    private String key;
    @Column(name = "value")
    private String value;
    @Column(name = "sort_order")
    private Integer sortOrder;

    @Column(name = "entity_type")
    @Enumerated(EnumType.STRING)
    private CustomFieldEntityType entityType;
    @Column(name = "entity_id")
    private Long entityId;

    @ElementCollection
    @CollectionTable(name = "custom_field_visible_role", joinColumns = @JoinColumn(name = "custom_field_id"))
    @Column(name = "role")
    @Enumerated(EnumType.STRING)
    private Set<Role> visibleRoles;

    public Set<Role> getVisibleRoles() {
        if (visibleRoles == null) {
            visibleRoles = new HashSet<>();
        }
        return visibleRoles;
    }
}
