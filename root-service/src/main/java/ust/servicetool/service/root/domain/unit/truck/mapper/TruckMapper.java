package ust.servicetool.service.root.domain.unit.truck.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.common.services.domain.BaseEntity;
import ust.servicetool.service.root.domain.contract.mapper.ContractMapper;
import ust.servicetool.service.root.domain.location.mapper.LocationMapper;
import ust.servicetool.service.root.domain.unit.attachment.Attachment;
import ust.servicetool.service.root.domain.unit.attachment.mapper.AttachmentMapper;
import ust.servicetool.service.root.domain.unit.dto.UnitBaseInfoDto;
import ust.servicetool.service.root.domain.unit.truck.Truck;
import ust.servicetool.service.root.domain.unit.truck.dto.TruckDto;
import ust.servicetool.service.root.domain.unit.truck.dto.TruckFullInfoDto;
import ust.servicetool.service.root.domain.unit.truck.dto.TruckHistoryDto;
import ust.servicetool.service.root.domain.unit.truck.dto.TruckSearchRequestDto;
import ust.servicetool.service.root.domain.unit.truck.dto.TruckSearchResultDto;
import ust.servicetool.service.root.domain.unit.truck.filter.TruckFilter;

import java.util.Comparator;
import java.util.List;

@Mapper(config = DefaultMapperConfiguration.class,
        uses = {AttachmentMapper.class, LocationMapper.class, ContractMapper.class})
public interface TruckMapper {

    TruckDto toDto(Truck truck);

    @Mapping(target = "attachments", source = "attachments", qualifiedByName = "toSortedAttachmentHistoryDtos")
    TruckHistoryDto toHistoryDto(Truck truck);

    @Named("toAttachmentHistoryDto")
    UnitBaseInfoDto toAttachmentHistoryDto(Attachment attachment);

    @Named("toSortedAttachmentHistoryDtos")
    default List<UnitBaseInfoDto> toSortedAttachmentHistoryDtos(List<Attachment> attachments) {
        return attachments.stream()
                .sorted(Comparator.comparing(BaseEntity::getId))
                .map(this::toAttachmentHistoryDto)
                .toList();
    }

    TruckFullInfoDto toFullInfoDto(Truck truck);

    List<TruckDto> toDtos(List<Truck> trucks);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "type", ignore = true)
    @Mapping(target = "model", ignore = true)
    @Mapping(target = "equipmentType", ignore = true)
    @Mapping(target = "documents", ignore = true)
    @Mapping(target = "location", ignore = true)
    @Mapping(target = "contract", ignore = true)
    @Mapping(target = "attachments", ignore = true)
    Truck toEntity(TruckDto truckDto);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "serialNumber", source = "serialNumber")
    @Mapping(target = "yearOfProduction", source = "yearOfProduction")
    @Mapping(target = "operatingHours", source = "operatingHours")
    @Mapping(target = "description", source = "description")
    void update(@MappingTarget Truck truckToUpdate, TruckDto truckUpdateFrom);

    TruckFilter requestToFilter(TruckSearchRequestDto searchRequestDto);

    TruckSearchResultDto toSearchResultDto(List<TruckDto> trucks, Integer currentPage,
                                           Integer totalPages, Long totalMatches);
}
