package ust.servicetool.service.root.domain.location.mapper;

import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.service.root.domain.company.mapper.CompanyMapper;
import ust.servicetool.service.root.domain.location.Location;
import ust.servicetool.service.root.domain.location.dto.LocationDto;
import ust.servicetool.service.root.domain.location.dto.LocationSearchRequestDto;
import ust.servicetool.service.root.domain.location.dto.LocationSearchResultDto;
import ust.servicetool.service.root.domain.location.filter.LocationFilter;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(config = DefaultMapperConfiguration.class,
        uses = {RegionMapper.class, CompanyMapper.class})
public interface LocationMapper {

    LocationDto toDto(Location location);

    List<LocationDto> toDtos(List<Location> locations);

    Location toEntity(LocationDto locationDto);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "name", source = "name")
    @Mapping(target = "description", source = "description")
    @Mapping(target = "address", source = "address")
    void update(@MappingTarget Location locationToUpdate, LocationDto locationUpdateFrom);

    LocationFilter requestToFilter(LocationSearchRequestDto searchRequestDto);

    LocationSearchResultDto toSearchResultDto(Iterable<Location> locations, Integer currentPage,
                                              Integer totalPages, Long totalMatches);
}
