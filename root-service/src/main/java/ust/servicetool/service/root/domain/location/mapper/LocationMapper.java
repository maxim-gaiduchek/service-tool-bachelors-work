package ust.servicetool.service.root.domain.location.mapper;

import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.common.services.domain.dto.BaseInfoWithDeletedDto;
import ust.servicetool.service.root.domain.company.Company;
import ust.servicetool.service.root.domain.company.mapper.CompanyMapper;
import ust.servicetool.service.root.domain.location.Location;
import ust.servicetool.service.root.domain.location.Region;
import ust.servicetool.service.root.domain.location.dto.LocationDto;
import ust.servicetool.service.root.domain.location.dto.LocationHistoryDto;
import ust.servicetool.service.root.domain.location.dto.LocationSearchRequestDto;
import ust.servicetool.service.root.domain.location.dto.LocationSearchResultDto;
import ust.servicetool.service.root.domain.location.filter.LocationFilter;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

import java.util.List;

@Mapper(config = DefaultMapperConfiguration.class,
        uses = {RegionMapper.class, CompanyMapper.class})
public interface LocationMapper {

    LocationDto toDto(Location location);

    @Mapping(target = "region", source = "region", qualifiedByName = "toLocationRegionHistoryDto")
    @Mapping(target = "company", source = "company", qualifiedByName = "toLocationCompanyHistoryDto")
    LocationHistoryDto toHistoryDto(Location location);

    @Named("toLocationRegionHistoryDto")
    BaseInfoWithDeletedDto toLocationRegionHistoryDto(Region region);

    @Named("toLocationCompanyHistoryDto")
    BaseInfoWithDeletedDto toLocationCompanyHistoryDto(Company company);

    List<LocationDto> toDtos(List<Location> locations);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "region", ignore = true)
    @Mapping(target = "company", ignore = true)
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
