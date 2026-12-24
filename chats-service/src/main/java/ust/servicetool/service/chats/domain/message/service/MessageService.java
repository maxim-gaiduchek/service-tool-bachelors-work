package ust.servicetool.service.chats.domain.message.service;

import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.eventnotifications.s3.model.S3EventNotificationRecord;
import ust.servicetool.common.services.document.domain.document.dto.DocumentUploadPartDto;
import ust.servicetool.service.chats.domain.chat.ChatHistoryType;
import ust.servicetool.service.chats.domain.message.Message;
import ust.servicetool.service.chats.domain.message.dto.MessageDto;

import java.time.ZonedDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface MessageService {

    Optional<Message> findById(UUID id);

    Message getByIdOrThrow(UUID id);

    List<Message> findAllByIds(Iterable<UUID> ids);

    List<Message> getChatHistory(UUID chatId, ZonedDateTime offset, ChatHistoryType historyType);

    List<Message> getAllByIdsOrThrow(Iterable<UUID> ids);

    Map<UUID, Long> getUnreadCountsByChatIdsAndUserId(Collection<UUID> chatIds, Long userId);

    Map<Long, Long> getUnreadCountsByChatIdAndUserIds(UUID chatId, Collection<Long> userIds);

    Map<UUID, Set<Long>> getSeenByUsers(Collection<UUID> messageIds);

    Long countUnreadByUserId(Long userId);

    Message save(Message message);

    Message save(MessageDto messageDto);

    Message save(MessageDto messageDto, Long senderUserId);

    Message updateSeenBy(MessageDto messageDto, Long seenByUserId);

    Message edit(MessageDto messageDto);

    void delete(MessageDto messageDto);

    void delete(UUID id);

    Message uploadDocument(UUID id, MultipartFile file);

    void completeDocumentUpload(UUID messageId, Long documentId, List<DocumentUploadPartDto> parts);

    Message setMessageDocumentProcessedAndSend(S3EventNotificationRecord eventNotificationRecord);

    int deleteUnprocessedMessagesCreatedBefore(ZonedDateTime createdAt);
}
