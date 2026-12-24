package ust.servicetool.service.root.domain.user.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.common.services.domain.dto.BaseInfoWithDeletedDto;
import ust.servicetool.common.services.domain.user.dto.UserBaseInfoCommonDto;
import ust.servicetool.service.root.domain.avatar.service.AvatarService;
import ust.servicetool.service.root.domain.location.Region;
import ust.servicetool.service.root.domain.user.Worker;
import ust.servicetool.service.root.domain.user.dto.CreateWorkerDto;
import ust.servicetool.service.root.domain.user.dto.UpdateWorkerDto;
import ust.servicetool.service.root.domain.user.dto.UserBaseInfoDto;
import ust.servicetool.service.root.domain.user.dto.WorkerDto;
import ust.servicetool.service.root.domain.user.dto.WorkerHistoryDto;
import ust.servicetool.service.root.domain.user.dto.WorkerSearchRequestDto;
import ust.servicetool.service.root.domain.user.dto.WorkerSearchResultDto;
import ust.servicetool.service.root.domain.user.filter.WorkerFilter;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

@Mapper(config = DefaultMapperConfiguration.class,
        uses = {AvatarService.class})
public interface WorkerMapper {

    @Named("toDto")
    @Mapping(target = "avatars", source = "id")
    @Mapping(target = "credentials.authEnabled", ignore = true)
    WorkerDto toDto(Worker worker);

    @Named("toDtoWithAuthEnabled")
    @Mapping(target = "avatars", source = "id")
    @Mapping(target = "credentials.authEnabled", source = "authEnabled")
    WorkerDto toDtoWithAuthEnabled(Worker worker);

    @Mapping(target = "roles", source = "roles", qualifiedByName = "toSortedRoles")
    @Mapping(target = "regions", source = "regions", qualifiedByName = "toSortedRegionHistoryDtos")
    WorkerHistoryDto toHistoryDto(Worker worker);

    @Named("toRegionHistoryDto")
    BaseInfoWithDeletedDto toRegionHistoryDto(Region region);

    @Named("toSortedRoles")
    default List<Role> toSortedRoles(Set<Role> roles) {
        return roles.stream()
                .sorted()
                .toList();
    }

    @Named("toSortedRegionHistoryDtos")
    default List<BaseInfoWithDeletedDto> toSortedRegionHistoryDtos(List<Region> regions) {
        return regions.stream()
                .sorted(Comparator.comparing(BaseEntity::getId))
                .map(this::toRegionHistoryDto)
                .toList();
    }

    @Mapping(target = "avatars", source = "id")
    UserBaseInfoDto toBaseInfoDto(Worker worker);

    @Mapping(target = "avatars", source = "id")
    UserBaseInfoCommonDto toBaseInfoCommonDto(Worker worker);

    @Named("toDtos")
    @IterableMapping(qualifiedByName = "toDto")
    List<WorkerDto> toDtos(List<Worker> workers);

    @Named("toDtosWithAuthEnabled")
    @IterableMapping(qualifiedByName = "toDtoWithAuthEnabled")
    List<WorkerDto> toDtosWithAuthEnabled(Iterable<Worker> workers);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "firstName", source = "workerDto.firstName")
    @Mapping(target = "lastName", source = "workerDto.lastName")
    @Mapping(target = "middleName", source = "workerDto.middleName")
    @Mapping(target = "sex", source = "workerDto.sex")
    @Mapping(target = "email", source = "workerDto.email")
    @Mapping(target = "phone", source = "workerDto.phone")
    @Mapping(target = "roles", source = "workerDto.roles")
    @Mapping(target = "authEnabled", source = "authEnabled")
    Worker toEntity(CreateWorkerDto workerDto, boolean authEnabled);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "firstName", source = "workerDtoUpdateFrom.firstName")
    @Mapping(target = "lastName", source = "workerDtoUpdateFrom.lastName")
    @Mapping(target = "middleName", source = "workerDtoUpdateFrom.middleName")
    @Mapping(target = "sex", source = "workerDtoUpdateFrom.sex")
    @Mapping(target = "email", source = "workerDtoUpdateFrom.email")
    @Mapping(target = "phone", source = "workerDtoUpdateFrom.phone")
    @Mapping(target = "roles", source = "workerDtoUpdateFrom.roles")
    @Mapping(target = "authEnabled", source = "authEnabled")
    void update(@MappingTarget Worker workerToUpdate, UpdateWorkerDto workerDtoUpdateFrom, boolean authEnabled);

    WorkerFilter requestToFilter(WorkerSearchRequestDto searchRequestDto);

    @Mapping(target = "workers", source = "workers", qualifiedByName = "toDtosWithAuthEnabled")
    WorkerSearchResultDto toSearchResultDto(Iterable<Worker> workers, Integer currentPage,
                                            Integer totalPages, Long totalMatches);
}
