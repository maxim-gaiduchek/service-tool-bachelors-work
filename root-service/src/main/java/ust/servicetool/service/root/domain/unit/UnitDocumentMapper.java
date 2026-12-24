package ust.servicetool.service.root.domain.unit;

import ust.servicetool.common.services.document.domain.document.mapper.DocumentMapper;
import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.service.root.domain.unit.dto.UnitDocumentDto;
import ust.servicetool.service.root.domain.unit.dto.UnitDocumentHistoryDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(config = DefaultMapperConfiguration.class,
        uses = {DocumentMapper.class})
public interface UnitDocumentMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "type", ignore = true)
    @Mapping(target = "unit", ignore = true)
    @Mapping(target = "document", ignore = true)
    UnitDocument toEntity(UnitDocumentDto unitDocumentDto);

    UnitDocumentDto toDto(UnitDocument unitDocument);

    List<UnitDocumentDto> toDtos(List<UnitDocument> unitDocuments);

    @Mapping(target = "fileName", source = "document.fileName")
    UnitDocumentHistoryDto toHistoryDto(UnitDocument unitDocument);
}
