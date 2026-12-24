package ust.servicetool.service.root.domain.customfield.datafactory;

import ust.servicetool.common.security.domain.Role;
import ust.servicetool.service.root.domain.customfield.CustomField;
import ust.servicetool.service.root.domain.customfield.CustomFieldEntityType;

import java.util.HashSet;
import java.util.Set;

public final class CustomFieldTestData {

    private CustomFieldTestData() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static CustomField createTestCustomField(int index, CustomFieldEntityType entityType, Long entityId,
                                                    Set<Role> visibleRoles) {
        return CustomField.builder()
                .key("TEST KEY " + index)
                .value("TEST VALUE " + index)
                .sortOrder(index)
                .entityType(entityType)
                .entityId(entityId)
                .visibleRoles(new HashSet<>(visibleRoles))
                .build();
    }
}
