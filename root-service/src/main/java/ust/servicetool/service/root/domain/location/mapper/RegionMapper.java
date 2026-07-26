package ust.servicetool.service.root.domain.location.mapper;

import ust.servicetool.service.root.domain.location.Region;
import ust.servicetool.service.root.domain.location.dto.RegionDto;
import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(config = DefaultMapperConfiguration.class)
public interface RegionMapper {

    RegionDto toDto(Region region);

    List<RegionDto> toDtos(List<Region> regions);

    Region toEntity(RegionDto regionDto);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "name", source = "name")
    @Mapping(target = "description", source = "description")
    void update(@MappingTarget Region regionToUpdate, RegionDto regionUpdateFrom);
}
