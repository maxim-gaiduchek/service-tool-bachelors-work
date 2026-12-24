package ust.servicetool.service.root.domain.user.mapper;

import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.domain.dto.BaseInfoWithDeletedDto;
import ust.servicetool.common.services.domain.user.dto.ContactPersonCommonDto;
import ust.servicetool.service.root.domain.avatar.service.AvatarService;
import ust.servicetool.service.root.domain.company.Company;
import ust.servicetool.service.root.domain.company.mapper.CompanyMapper;
import ust.servicetool.service.root.domain.location.Location;
import ust.servicetool.service.root.domain.location.mapper.LocationMapper;
import ust.servicetool.service.root.domain.user.ContactPerson;
import ust.servicetool.service.root.domain.user.dto.ContactPersonDto;
import ust.servicetool.service.root.domain.user.dto.ContactPersonHistoryDto;
import ust.servicetool.service.root.domain.user.dto.ContactPersonSearchRequestDto;
import ust.servicetool.service.root.domain.user.dto.ContactPersonSearchResultDto;
import ust.servicetool.service.root.domain.user.dto.CreateContactPersonDto;
import ust.servicetool.service.root.domain.user.dto.UpdateContactPersonDto;
import ust.servicetool.service.root.domain.user.filter.ContactPersonFilter;
import org.mapstruct.BeanMapping;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

import java.util.Comparator;
import java.util.List;

@Mapper(config = DefaultMapperConfiguration.class,
        uses = {AvatarService.class, CompanyMapper.class, LocationMapper.class})
public interface ContactPersonMapper {

    @Named("toDto")
    @Mapping(target = "avatars", source = "id")
    @Mapping(target = "credentials.authEnabled", ignore = true)
    ContactPersonDto toDto(ContactPerson contactPerson);

    @Named("toDtoWithoutAvatars")
    @Mapping(target = "avatars", ignore = true)
    @Mapping(target = "credentials.authEnabled", ignore = true)
    ContactPersonDto toDtoWithoutAvatars(ContactPerson contactPerson);

    @Named("toDtoWithAuthEnabled")
    @Mapping(target = "avatars", source = "id")
    @Mapping(target = "credentials.authEnabled", source = "authEnabled")
    ContactPersonDto toDtoWithAuthEnabled(ContactPerson contactPerson);

    @Mapping(target = "company", source = "company", qualifiedByName = "toCompanyHistoryDto")
    @Mapping(target = "locations", source = "locations", qualifiedByName = "toSortedLocationHistoryDtos")
    ContactPersonHistoryDto toHistoryDto(ContactPerson contactPerson);

    @Named("toCompanyHistoryDto")
    BaseInfoWithDeletedDto toCompanyHistoryDto(Company company);

    @Named("toLocationHistoryDto")
    BaseInfoWithDeletedDto toLocationHistoryDto(Location location);

    @Named("toSortedLocationHistoryDtos")
    default List<BaseInfoWithDeletedDto> toSortedLocationHistoryDtos(List<Location> locations) {
        return locations.stream()
                .sorted(Comparator.comparing(BaseEntity::getId))
                .map(this::toLocationHistoryDto)
                .toList();
    }

    @Mapping(target = "avatars", source = "id")
    ContactPersonCommonDto toCommonDto(ContactPerson contactPerson);

    @Named("toDtos")
    @IterableMapping(qualifiedByName = "toDto")
    List<ContactPersonDto> toDtos(List<ContactPerson> contactPeople);

    @Named("toDtosWithAuthEnabled")
    @IterableMapping(qualifiedByName = "toDtoWithAuthEnabled")
    List<ContactPersonDto> toDtosWithAuthEnabled(Iterable<ContactPerson> workers);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "firstName", source = "contactPersonDto.firstName")
    @Mapping(target = "lastName", source = "contactPersonDto.lastName")
    @Mapping(target = "middleName", source = "contactPersonDto.middleName")
    @Mapping(target = "sex", source = "contactPersonDto.sex")
    @Mapping(target = "email", source = "contactPersonDto.email")
    @Mapping(target = "phone", source = "contactPersonDto.phone")
    @Mapping(target = "authEnabled", source = "authEnabled")
    ContactPerson toEntity(CreateContactPersonDto contactPersonDto, boolean authEnabled);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "firstName", source = "contactPersonDtoUpdateFrom.firstName")
    @Mapping(target = "lastName", source = "contactPersonDtoUpdateFrom.lastName")
    @Mapping(target = "middleName", source = "contactPersonDtoUpdateFrom.middleName")
    @Mapping(target = "sex", source = "contactPersonDtoUpdateFrom.sex")
    @Mapping(target = "email", source = "contactPersonDtoUpdateFrom.email")
    @Mapping(target = "phone", source = "contactPersonDtoUpdateFrom.phone")
    @Mapping(target = "authEnabled", source = "authEnabled")
    void update(@MappingTarget ContactPerson contactPersonToUpdate, UpdateContactPersonDto contactPersonDtoUpdateFrom,
                boolean authEnabled);

    ContactPersonFilter requestToFilter(ContactPersonSearchRequestDto searchRequestDto);

    @Mapping(target = "contactPeople", source = "contactPeople", qualifiedByName = "toDtosWithAuthEnabled")
    ContactPersonSearchResultDto toSearchResultDto(Iterable<ContactPerson> contactPeople, Integer currentPage,
                                                   Integer totalPages, Long totalMatches);
}
