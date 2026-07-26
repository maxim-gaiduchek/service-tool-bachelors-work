package ust.servicetool.service.root.domain.unit;

import ust.servicetool.common.services.document.domain.document.mapper.DocumentMapper;
import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.service.root.domain.unit.dto.UnitDocumentDto;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = DefaultMapperConfiguration.class,
        uses = {DocumentMapper.class})
public interface UnitDocumentMapper {

    UnitDocument toEntity(UnitDocumentDto unitDocumentDto);

    UnitDocumentDto toDto(UnitDocument unitDocument);

    List<UnitDocumentDto> toDtos(List<UnitDocument> unitDocuments);
}
