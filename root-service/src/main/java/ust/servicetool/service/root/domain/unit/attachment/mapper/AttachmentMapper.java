package ust.servicetool.service.root.domain.unit.attachment.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.service.root.domain.contract.mapper.ContractMapper;
import ust.servicetool.service.root.domain.location.mapper.LocationMapper;
import ust.servicetool.service.root.domain.unit.attachment.Attachment;
import ust.servicetool.service.root.domain.unit.attachment.dto.AttachmentDto;
import ust.servicetool.service.root.domain.unit.attachment.dto.AttachmentHistoryDto;
import ust.servicetool.service.root.domain.unit.attachment.dto.AttachmentSearchRequestDto;
import ust.servicetool.service.root.domain.unit.attachment.dto.AttachmentSearchResultDto;
import ust.servicetool.service.root.domain.unit.attachment.filter.AttachmentFilter;
import ust.servicetool.service.root.domain.unit.mapper.UnitMapper;

import java.util.List;

@Mapper(config = DefaultMapperConfiguration.class,
        uses = {LocationMapper.class, ContractMapper.class, UnitMapper.class})
public interface AttachmentMapper {

    AttachmentDto toDto(Attachment attachment);

    List<AttachmentDto> toDtos(List<Attachment> attachments);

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
    @Mapping(target = "truck", ignore = true)
    Attachment toEntity(AttachmentDto attachmentDto);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "serialNumber", source = "serialNumber")
    @Mapping(target = "yearOfProduction", source = "yearOfProduction")
    @Mapping(target = "description", source = "description")
    void update(@MappingTarget Attachment attachmentToUpdate, AttachmentDto attachmentUpdateFrom);

    AttachmentFilter requestToFilter(AttachmentSearchRequestDto searchRequestDto);

    AttachmentSearchResultDto toSearchResultDto(List<AttachmentDto> attachments, Integer currentPage,
                                                Integer totalPages, Long totalMatches);

    AttachmentHistoryDto toHistoryDto(Attachment attachment);
}
