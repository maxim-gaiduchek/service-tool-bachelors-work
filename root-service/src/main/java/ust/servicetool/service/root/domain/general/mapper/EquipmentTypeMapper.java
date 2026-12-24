package ust.servicetool.service.root.domain.general.mapper;

import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.service.root.domain.general.EquipmentType;
import ust.servicetool.service.root.domain.general.dto.EquipmentTypeDto;
import ust.servicetool.service.root.domain.general.dto.EquipmentTypeSearchRequestDto;
import ust.servicetool.service.root.domain.general.filter.EquipmentTypeFilter;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(config = DefaultMapperConfiguration.class)
public interface EquipmentTypeMapper {

    EquipmentTypeDto toDto(EquipmentType equipmentType);

    List<EquipmentTypeDto> toDtos(List<EquipmentType> equipmentTypes);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    EquipmentType toEntity(EquipmentTypeDto equipmentTypeDto);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "names", source = "names")
    @Mapping(target = "descriptions", source = "descriptions")
    void update(@MappingTarget EquipmentType equipmentTypeToUpdate, EquipmentTypeDto equipmentTypeUpdateFrom);

    EquipmentTypeFilter requestToFilter(EquipmentTypeSearchRequestDto requestDto);
}
