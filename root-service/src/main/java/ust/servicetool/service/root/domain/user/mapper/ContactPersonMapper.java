package ust.servicetool.service.root.domain.user.mapper;

import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.common.services.domain.user.dto.ContactPersonCommonDto;
import ust.servicetool.service.root.domain.avatar.service.AvatarService;
import ust.servicetool.service.root.domain.company.mapper.CompanyMapper;
import ust.servicetool.service.root.domain.location.mapper.LocationMapper;
import ust.servicetool.service.root.domain.user.ContactPerson;
import ust.servicetool.service.root.domain.user.dto.ContactPersonDto;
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

import java.util.List;

@Mapper(config = DefaultMapperConfiguration.class,
        uses = {AvatarService.class, CompanyMapper.class, LocationMapper.class})
public interface ContactPersonMapper {

    @Named("toDto")
    @Mapping(target = "avatars", source = "id")
    @Mapping(target = "authEnabled", ignore = true)
    ContactPersonDto toDto(ContactPerson contactPerson);

    @Named("toDtoWithAuthEnabled")
    @Mapping(target = "avatars", source = "id")
    ContactPersonDto toDtoWithAuthEnabled(ContactPerson contactPerson);

    @Mapping(target = "avatars", source = "id")
    ContactPersonCommonDto toCommonDto(ContactPerson contactPerson);

    @Named("toDtos")
    @IterableMapping(qualifiedByName = "toDto")
    List<ContactPersonDto> toDtos(List<ContactPerson> contactPeople);

    @Named("toDtosWithAuthEnabled")
    @IterableMapping(qualifiedByName = "toDtoWithAuthEnabled")
    List<ContactPersonDto> toDtosWithAuthEnabled(Iterable<ContactPerson> workers);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "firstName", source = "firstName")
    @Mapping(target = "lastName", source = "lastName")
    @Mapping(target = "middleName", source = "middleName")
    @Mapping(target = "sex", source = "sex")
    @Mapping(target = "email", source = "email")
    @Mapping(target = "phone", source = "phone")
    @Mapping(target = "authEnabled", source = "authEnabled")
    ContactPerson toEntity(CreateContactPersonDto contactPersonDto);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "firstName", source = "firstName")
    @Mapping(target = "lastName", source = "lastName")
    @Mapping(target = "middleName", source = "middleName")
    @Mapping(target = "sex", source = "sex")
    @Mapping(target = "email", source = "email")
    @Mapping(target = "phone", source = "phone")
    @Mapping(target = "authEnabled", source = "authEnabled")
    void update(@MappingTarget ContactPerson contactPersonToUpdate, UpdateContactPersonDto contactPersonDtoUpdateFrom);

    ContactPersonFilter requestToFilter(ContactPersonSearchRequestDto searchRequestDto);

    @Mapping(target = "contactPeople", source = "contactPeople", qualifiedByName = "toDtosWithAuthEnabled")
    ContactPersonSearchResultDto toSearchResultDto(Iterable<ContactPerson> contactPeople, Integer currentPage,
                                                   Integer totalPages, Long totalMatches);
}
