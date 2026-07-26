package ust.servicetool.common.services.document.domain.document.mapper;

import ust.servicetool.common.services.document.domain.document.Document;
import ust.servicetool.common.services.document.domain.document.dto.DocumentDto;
import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import org.mapstruct.Mapper;

@Mapper(config = DefaultMapperConfiguration.class)
public interface DocumentMapper {

    DocumentDto toDto(Document document);
}
