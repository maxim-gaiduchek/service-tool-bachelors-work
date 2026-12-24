package ust.servicetool.service.root.domain.history;

import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.service.root.domain.user.User;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldNameConstants;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@SuperBuilder
@Entity
@Table(name = "history")
@FieldNameConstants
public class History extends BaseEntity {

    @Column(name = "entity_id")
    private Long entityId;
    @Column(name = "entity_type")
    @Enumerated(EnumType.STRING)
    private HistoryEntityType entityType;
    @Column(name = "linked_entity_id")
    private Long linkedEntityId;
    @Column(name = "linked_entity_type")
    @Enumerated(EnumType.STRING)
    private HistoryEntityType linkedEntityType;
    @ManyToOne
    @JoinColumn(name = "created_by")
    private User createdByUser;
    @Column(name = "operation_type")
    @Enumerated(EnumType.STRING)
    private HistoryOperationType operationType;
    @Column(name = "action")
    @Enumerated(EnumType.STRING)
    private HistoryAction action;
    @Column(name = "changes", columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private List<HistoryChangeItem> changes;

    @Column(name = "restricted")
    private boolean restricted;

    @ElementCollection
    @CollectionTable(name = "history_visible_role", joinColumns = @JoinColumn(name = "history_id"))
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
