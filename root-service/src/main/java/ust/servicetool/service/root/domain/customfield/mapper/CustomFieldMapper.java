package ust.servicetool.service.root.domain.customfield.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.service.root.domain.customfield.CustomField;
import ust.servicetool.service.root.domain.customfield.dto.CustomFieldDto;
import ust.servicetool.service.root.domain.customfield.dto.CustomFieldHistoryDto;
import ust.servicetool.service.root.domain.customfield.dto.CustomFieldsHistoryDto;

import java.util.List;
import java.util.Set;

@Mapper(config = DefaultMapperConfiguration.class)
public interface CustomFieldMapper {

    CustomFieldDto toDto(CustomField customField);

    @Mapping(target = "visibleRoles", ignore = true)
    CustomFieldDto toDtoWithoutVisibleRoles(CustomField customField);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "key", source = "key")
    @Mapping(target = "value", source = "value")
    @Mapping(target = "visibleRoles", source = "visibleRoles", qualifiedByName = "toSortedRoles")
    CustomFieldHistoryDto toHistoryDto(CustomField customField);

    default CustomFieldsHistoryDto toHistoryDto(Long entityId, List<CustomField> customFields) {
        return CustomFieldsHistoryDto.builder()
                .id(entityId)
                .customFields(customFields.stream()
                        .map(this::toHistoryDto)
                        .toList())
                .build();
    }

    @Named("toSortedRoles")
    default List<Role> toSortedRoles(Set<Role> roles) {
        return roles.stream()
                .sorted()
                .toList();
    }
}
