package ust.servicetool.service.chats.domain.document.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ust.servicetool.common.services.configuration.DefaultMapperConfiguration;
import ust.servicetool.common.services.document.domain.document.Document;
import ust.servicetool.common.services.document.domain.document.dto.DocumentUploadPartDto;
import ust.servicetool.service.chats.domain.document.MessageDocument;
import ust.servicetool.service.chats.domain.document.dto.MessageDocumentDto;
import ust.servicetool.service.chats.domain.message.Message;

import java.util.List;
import java.util.UUID;

@Mapper(config = DefaultMapperConfiguration.class)
public interface MessageDocumentMapper {

    MessageDocumentDto toDto(Document document, String url, String uploadUrl, List<DocumentUploadPartDto> uploadParts,
                             String posterUrl, String posterUploadUrl, UUID temporaryId);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "message", source = "message")
    @Mapping(target = "document", source = "document")
    @Mapping(target = "processed", source = "processed")
    @Mapping(target = "temporaryId", source = "temporaryId")
    MessageDocument build(Message message, Document document, Boolean processed, UUID temporaryId);
}
