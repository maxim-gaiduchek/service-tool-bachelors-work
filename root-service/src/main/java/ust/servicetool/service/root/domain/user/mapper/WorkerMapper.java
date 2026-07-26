package ust.servicetool.service.root.domain.user.mapper;

import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.common.services.domain.user.dto.UserBaseInfoCommonDto;
import ust.servicetool.service.root.domain.avatar.service.AvatarService;
import ust.servicetool.service.root.domain.user.Worker;
import ust.servicetool.service.root.domain.user.dto.CreateWorkerDto;
import ust.servicetool.service.root.domain.user.dto.UpdateWorkerDto;
import ust.servicetool.service.root.domain.user.dto.UserBaseInfoDto;
import ust.servicetool.service.root.domain.user.dto.WorkerDto;
import ust.servicetool.service.root.domain.user.dto.WorkerSearchRequestDto;
import ust.servicetool.service.root.domain.user.dto.WorkerSearchResultDto;
import ust.servicetool.service.root.domain.user.filter.WorkerFilter;
import org.mapstruct.BeanMapping;
import org.mapstruct.IterableMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

import java.util.List;

@Mapper(config = DefaultMapperConfiguration.class,
        uses = {AvatarService.class})
public interface WorkerMapper {

    @Named("toDto")
    @Mapping(target = "avatars", source = "id")
    @Mapping(target = "authEnabled", ignore = true)
    WorkerDto toDto(Worker worker);

    @Named("toDtoWithAuthEnabled")
    @Mapping(target = "avatars", source = "id")
    WorkerDto toDtoWithAuthEnabled(Worker worker);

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
    @Mapping(target = "firstName", source = "firstName")
    @Mapping(target = "lastName", source = "lastName")
    @Mapping(target = "middleName", source = "middleName")
    @Mapping(target = "sex", source = "sex")
    @Mapping(target = "email", source = "email")
    @Mapping(target = "phone", source = "phone")
    @Mapping(target = "roles", source = "roles")
    @Mapping(target = "authEnabled", source = "authEnabled")
    Worker toEntity(CreateWorkerDto workerDto);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "firstName", source = "firstName")
    @Mapping(target = "lastName", source = "lastName")
    @Mapping(target = "middleName", source = "middleName")
    @Mapping(target = "sex", source = "sex")
    @Mapping(target = "email", source = "email")
    @Mapping(target = "phone", source = "phone")
    @Mapping(target = "roles", source = "roles")
    @Mapping(target = "authEnabled", source = "authEnabled")
    void update(@MappingTarget Worker workerToUpdate, UpdateWorkerDto workerDtoUpdateFrom);

    WorkerFilter requestToFilter(WorkerSearchRequestDto searchRequestDto);

    @Mapping(target = "workers", source = "workers", qualifiedByName = "toDtosWithAuthEnabled")
    WorkerSearchResultDto toSearchResultDto(Iterable<Worker> workers, Integer currentPage,
                                            Integer totalPages, Long totalMatches);
}
