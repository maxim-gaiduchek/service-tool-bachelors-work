package ust.servicetool.service.root.domain.general.mapper;

import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.service.root.domain.general.Manufacturer;
import ust.servicetool.service.root.domain.general.dto.ManufacturerDto;
import ust.servicetool.service.root.domain.general.dto.ManufacturerSearchRequestDto;
import ust.servicetool.service.root.domain.general.filter.ManufacturerFilter;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(config = DefaultMapperConfiguration.class)
public interface ManufacturerMapper {

    ManufacturerDto toDto(Manufacturer manufacturer);

    List<ManufacturerDto> toDtos(List<Manufacturer> manufacturers);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    Manufacturer toEntity(ManufacturerDto manufacturerDto);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "name", source = "name")
    @Mapping(target = "description", source = "description")
    void update(@MappingTarget Manufacturer manufacturerToUpdate, ManufacturerDto manufacturerUpdateFrom);

    ManufacturerFilter requestToFilter(ManufacturerSearchRequestDto requestDto);
}
