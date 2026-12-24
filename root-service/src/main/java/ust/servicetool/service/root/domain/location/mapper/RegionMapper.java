package ust.servicetool.service.root.domain.location.mapper;

import ust.servicetool.service.root.domain.location.Region;
import ust.servicetool.service.root.domain.location.dto.RegionDto;
import ust.servicetool.service.root.domain.location.dto.RegionHistoryDto;
import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(config = DefaultMapperConfiguration.class)
public interface RegionMapper {

    RegionDto toDto(Region region);

    RegionHistoryDto toHistoryDto(Region region);

    List<RegionDto> toDtos(List<Region> regions);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    Region toEntity(RegionDto regionDto);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "name", source = "name")
    @Mapping(target = "description", source = "description")
    void update(@MappingTarget Region regionToUpdate, RegionDto regionUpdateFrom);
}
