package ust.servicetool.service.chats.domain.message.service.impl;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ust.servicetool.common.security.service.SecurityProvider;
import ust.servicetool.common.services.document.domain.document.Document;
import ust.servicetool.common.services.document.domain.document.DocumentType;
import ust.servicetool.common.services.document.domain.document.dto.DocumentUploadPartDto;
import ust.servicetool.common.services.document.domain.document.repository.DocumentRepository;
import ust.servicetool.common.services.document.domain.service.FileStorageService;
import ust.servicetool.common.services.domain.dto.UuidBaseInfoDto;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.StateConflictException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.service.chats.configuration.AbstractIntegrationTest;
import ust.servicetool.service.chats.domain.chat.Chat;
import ust.servicetool.service.chats.domain.chat.ChatHistoryType;
import ust.servicetool.service.chats.domain.chat.ChatMember;
import ust.servicetool.service.chats.domain.chat.ChatType;
import ust.servicetool.service.chats.domain.chat.exception.code.ChatExceptionCode;
import ust.servicetool.service.chats.domain.chat.repository.ChatMemberRepository;
import ust.servicetool.service.chats.domain.chat.repository.ChatRepository;
import ust.servicetool.service.chats.domain.chat.service.ChatProducer;
import ust.servicetool.service.chats.domain.document.constant.MessageDocumentConstants;
import ust.servicetool.service.chats.domain.document.dto.MessageDocumentDto;
import ust.servicetool.service.chats.domain.document.exception.code.MessageDocumentExceptionCode;
import ust.servicetool.service.chats.domain.message.Message;
import ust.servicetool.service.chats.domain.message.MessageType;
import ust.servicetool.service.chats.domain.message.dto.MessageDto;
import ust.servicetool.service.chats.domain.message.exception.code.MessageExceptionCode;
import ust.servicetool.service.chats.domain.message.repository.MessageRepository;
import ust.servicetool.service.chats.domain.message.service.MessageProducer;

import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static ust.servicetool.service.chats.domain.chat.datafactory.ChatTestData.createTestChat;
import static ust.servicetool.service.chats.domain.document.datafactory.MessageDocumentTestData.createTestMessageDocumentDto;
import static ust.servicetool.service.chats.domain.document.datafactory.MessageDocumentTestData.createTestS3EventRecord;
import static ust.servicetool.service.chats.domain.document.datafactory.MessageDocumentTestData.createTestVideoMessageDocumentDto;
import static ust.servicetool.service.chats.domain.message.datafactory.MessageTestData.createTestMessage;

class MessageServiceImplIT extends AbstractIntegrationTest {

    private static final Long SENDER_USER_ID = 1L;
    private static final Long READER_USER_ID = 2L;
    private static final long LARGE_VIDEO_SIZE = 100L * 1024 * 1024;
    private static final String UPLOAD_ID = "upload-id";
    private static final String PUT_EVENT = "ObjectCreated:Put";
    private static final String COMPLETE_MULTIPART_UPLOAD_EVENT = "ObjectCreated:CompleteMultipartUpload";

    @Autowired
    private MessageServiceImpl messageService;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private ChatRepository chatRepository;

    @Autowired
    private ChatMemberRepository chatMemberRepository;

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private EntityManager entityManager;

    @MockitoBean
    private SecurityProvider securityProvider;

    @MockitoBean
    private ChatProducer chatProducer;

    @MockitoBean
    private MessageProducer messageProducer;

    private Chat openChat;
    private Chat closedChat;
    private Message firstMessage;
    private Message secondMessage;
    private Message closedChatMessage;
    private ZonedDateTime firstProcessedAt;
    private ZonedDateTime secondProcessedAt;

    @BeforeEach
    void setUp() {
        messageRepository.deleteAll();
        chatRepository.deleteAll();

        openChat = chatRepository.save(createTestChat(ChatType.GROUP, "Open", null, false,
                SENDER_USER_ID, READER_USER_ID));
        closedChat = chatRepository.save(createTestChat(ChatType.GROUP, "Closed", null, true,
                SENDER_USER_ID, READER_USER_ID));

        firstProcessedAt = ZonedDateTime.now().minusMinutes(10).truncatedTo(ChronoUnit.MICROS);
        secondProcessedAt = ZonedDateTime.now().minusMinutes(5).truncatedTo(ChronoUnit.MICROS);
        var openSender = fetchMember(openChat, SENDER_USER_ID);
        firstMessage = messageRepository.save(createTestMessage(openChat, openSender, "First", firstProcessedAt));
        secondMessage = messageRepository.save(createTestMessage(openChat, openSender, "Second", secondProcessedAt));
        closedChatMessage = messageRepository.save(createTestMessage(closedChat, fetchMember(closedChat, SENDER_USER_ID),
                "Closed", firstProcessedAt));

        openChat.setLastMessageId(secondMessage.getId());
        var reader = fetchMember(openChat, READER_USER_ID);
        reader.setLastSeenMessageId(secondMessage.getId());
        reader.setLastSeenMessageAt(secondProcessedAt);
        chatRepository.save(openChat);
        entityManager.flush();
        entityManager.clear();

        when(securityProvider.fetchUserId()).thenReturn(SENDER_USER_ID);
    }

    @Test
    void save_shouldSaveTextMessageAndSetLastMessage_whenChatIsOpen() {
        var result = messageService.save(buildMessageDto(openChat.getId(), "  Hello  "), SENDER_USER_ID);
        entityManager.flush();
        entityManager.clear();

        var savedMessage = messageRepository.findById(result.getId()).orElseThrow();
        assertThat(savedMessage.getContent()).isEqualTo("Hello");
        assertThat(savedMessage.getProcessed()).isTrue();
        assertThat(chatRepository.findById(openChat.getId()).orElseThrow().getLastMessageId())
                .isEqualTo(result.getId());
    }

    @Test
    void save_shouldThrowStateConflictException_whenChatIsClosed() {
        var messageDto = buildMessageDto(closedChat.getId(), "Hello");

        assertThatThrownBy(() -> messageService.save(messageDto, SENDER_USER_ID))
                .isInstanceOf(StateConflictException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", ChatExceptionCode.CHAT_IS_CLOSED);
    }

    @Test
    void save_shouldThrowValidationException_whenContentIsEmpty() {
        var messageDto = buildMessageDto(openChat.getId(), "   ");

        assertThatThrownBy(() -> messageService.save(messageDto, SENDER_USER_ID))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", MessageExceptionCode.MESSAGE_CONTENT_IS_EMPTY);
    }

    @Test
    void edit_shouldUpdateContent_whenChatIsOpen() {
        messageService.edit(MessageDto.builder().id(firstMessage.getId()).content(" Edited ").build());
        entityManager.flush();
        entityManager.clear();

        var editedMessage = messageRepository.findById(firstMessage.getId()).orElseThrow();
        assertThat(editedMessage.getContent()).isEqualTo("Edited");
        assertThat(editedMessage.getEditedAt()).isNotNull();
    }

    @Test
    void edit_shouldThrowStateConflictException_whenChatIsClosed() {
        var messageDto = MessageDto.builder().id(closedChatMessage.getId()).content("Edited").build();

        assertThatThrownBy(() -> messageService.edit(messageDto))
                .isInstanceOf(StateConflictException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", ChatExceptionCode.CHAT_IS_CLOSED);
    }

    @Test
    void delete_shouldThrowStateConflictException_whenChatIsClosed() {
        var messageId = closedChatMessage.getId();

        assertThatThrownBy(() -> messageService.delete(messageId))
                .isInstanceOf(StateConflictException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", ChatExceptionCode.CHAT_IS_CLOSED);
    }

    @Test
    void delete_shouldMoveLastMessageAndLastSeenToPreviousMessage_whenLastMessageIsDeleted() {
        messageService.delete(secondMessage.getId());
        entityManager.flush();
        entityManager.clear();

        assertThat(messageRepository.findById(secondMessage.getId())).isEmpty();
        assertThat(chatRepository.findById(openChat.getId()).orElseThrow().getLastMessageId())
                .isEqualTo(firstMessage.getId());
        var reader = chatMemberRepository.findById(fetchMember(openChat, READER_USER_ID).getId()).orElseThrow();
        assertThat(reader.getLastSeenMessageId()).isEqualTo(firstMessage.getId());
    }

    @Test
    void updateSeenBy_shouldKeepLastSeenMessage_whenOlderMessageIsSeen() {
        messageService.updateSeenBy(MessageDto.builder().id(firstMessage.getId()).build(), READER_USER_ID);
        entityManager.flush();
        entityManager.clear();

        var reader = chatMemberRepository.findById(fetchMember(openChat, READER_USER_ID).getId()).orElseThrow();
        assertThat(reader.getLastSeenMessageId()).isEqualTo(secondMessage.getId());
        assertThat(reader.getLastSeenMessageAt()).isCloseTo(secondProcessedAt, within(1, ChronoUnit.MICROS));
    }

    @Test
    void updateSeenBy_shouldMoveLastSeenMessageForward_whenNewerMessageIsSeen() {
        messageService.updateSeenBy(MessageDto.builder().id(secondMessage.getId()).build(), SENDER_USER_ID);
        entityManager.flush();
        entityManager.clear();

        var sender = chatMemberRepository.findById(fetchMember(openChat, SENDER_USER_ID).getId()).orElseThrow();
        assertThat(sender.getLastSeenMessageId()).isEqualTo(secondMessage.getId());
        assertThat(sender.getLastSeenMessageAt()).isCloseTo(secondProcessedAt, within(1, ChronoUnit.MICROS));
    }

    @Test
    void getChatHistory_shouldThrowValidationException_whenOffsetIsMissingForOlderHistory() {
        var chatId = openChat.getId();

        assertThatThrownBy(() -> messageService.getChatHistory(chatId, null, ChatHistoryType.OLDER))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", MessageExceptionCode.MESSAGE_HISTORY_OFFSET_IS_REQUIRED);
    }

    @Test
    void getChatHistory_shouldReturnOlderMessages_whenOffsetIsSet() {
        var result = messageService.getChatHistory(openChat.getId(), secondProcessedAt, ChatHistoryType.OLDER);

        assertThat(result)
                .extracting(Message::getId)
                .containsExactly(firstMessage.getId());
    }

    @Test
    void save_shouldCreateVideoDocumentWithPosterAndMultipartUpload_whenVideoIsLarge() {
        mockMultipartUpload();
        var messageDto = buildMessageDto(openChat.getId(), MessageType.MEDIA,
                createTestVideoMessageDocumentDto("clip.mp4", LARGE_VIDEO_SIZE));

        var result = messageService.save(messageDto, SENDER_USER_ID);
        entityManager.flush();
        entityManager.clear();

        var savedMessage = messageRepository.findById(result.getId()).orElseThrow();
        assertThat(savedMessage.getType()).isEqualTo(MessageType.MEDIA);
        assertThat(savedMessage.getProcessed()).isFalse();
        var document = savedMessage.getDocuments().getFirst().getDocument();
        assertThat(document.getDocumentType()).isEqualTo(DocumentType.VIDEO);
        assertThat(document.getContentType()).isEqualTo("video/mp4");
        assertThat(document.getDuration()).isEqualTo(12.5);
        assertThat(document.getS3UploadId()).isEqualTo(UPLOAD_ID);
        assertThat(document.getPoster().getDocumentType()).isEqualTo(DocumentType.IMAGE);
        assertThat(document.getPoster().getContentType()).isEqualTo("image/jpeg");
        assertThat(document.getPoster().getS3ObjectName()).endsWith("/posters/poster.jpeg");
    }

    @Test
    void save_shouldCreateFileDocumentWithoutContentType_whenMessageTypeAndContentTypeAreMissing() {
        var messageDto = buildMessageDto(openChat.getId(), null,
                createTestMessageDocumentDto("report.pdf", 1024L, null));

        var result = messageService.save(messageDto, SENDER_USER_ID);
        entityManager.flush();
        entityManager.clear();

        var savedMessage = messageRepository.findById(result.getId()).orElseThrow();
        assertThat(savedMessage.getType()).isEqualTo(MessageType.FILE);
        var document = savedMessage.getDocuments().getFirst().getDocument();
        assertThat(document.getDocumentType()).isEqualTo(DocumentType.FILE);
        assertThat(document.getContentType()).isNull();
        assertThat(document.getS3UploadId()).isNull();
        assertThat(document.getPoster()).isNull();
    }

    @Test
    void save_shouldUploadInOnePart_whenClientDoesNotUploadInParts() {
        when(fileStorageService.requiresMultipartUpload(LARGE_VIDEO_SIZE)).thenReturn(true);
        var documentDto = createTestVideoMessageDocumentDto("clip.mp4", LARGE_VIDEO_SIZE);
        documentDto.setUploadInParts(false);

        var result = messageService.save(buildMessageDto(openChat.getId(), MessageType.MEDIA, documentDto),
                SENDER_USER_ID);
        entityManager.flush();
        entityManager.clear();

        var document = messageRepository.findById(result.getId()).orElseThrow().getDocuments().getFirst().getDocument();
        assertThat(document.getS3UploadId()).isNull();
    }

    @Test
    void save_shouldCreateMediaMessageWithImagesAndVideos_whenTypeIsMissingAndAllDocumentsAreMedia() {
        var messageDto = buildMessageDto(openChat.getId(), null,
                createTestMessageDocumentDto("photo.png", 1024L, "image/png"),
                createTestVideoMessageDocumentDto("clip.mp4", 2048L));

        var result = messageService.save(messageDto, SENDER_USER_ID);
        entityManager.flush();
        entityManager.clear();

        var savedMessage = messageRepository.findById(result.getId()).orElseThrow();
        assertThat(savedMessage.getType()).isEqualTo(MessageType.MEDIA);
        assertThat(savedMessage.getDocuments())
                .extracting(messageDocument -> messageDocument.getDocument().getDocumentType())
                .containsExactlyInAnyOrder(DocumentType.IMAGE, DocumentType.VIDEO);
    }

    @Test
    void save_shouldCreateFileMessage_whenTypeIsMissingAndDocumentsAreMixed() {
        var messageDto = buildMessageDto(openChat.getId(), null,
                createTestMessageDocumentDto("photo.png", 1024L, "image/png"),
                createTestMessageDocumentDto("report.pdf", 4096L, "application/pdf"));

        var result = messageService.save(messageDto, SENDER_USER_ID);
        entityManager.flush();
        entityManager.clear();

        var savedMessage = messageRepository.findById(result.getId()).orElseThrow();
        assertThat(savedMessage.getType()).isEqualTo(MessageType.FILE);
        assertThat(savedMessage.getDocuments())
                .extracting(messageDocument -> messageDocument.getDocument().getDocumentType())
                .containsOnly(DocumentType.FILE);
    }

    @Test
    void save_shouldCreateFileDocumentsWithoutPosters_whenMediaIsSentAsFiles() {
        var messageDto = buildMessageDto(openChat.getId(), MessageType.FILE,
                createTestMessageDocumentDto("photo.png", 1024L, "image/png"),
                createTestVideoMessageDocumentDto("clip.mp4", 2048L));

        var result = messageService.save(messageDto, SENDER_USER_ID);
        entityManager.flush();
        entityManager.clear();

        var savedMessage = messageRepository.findById(result.getId()).orElseThrow();
        assertThat(savedMessage.getType()).isEqualTo(MessageType.FILE);
        assertThat(savedMessage.getDocuments())
                .extracting(messageDocument -> messageDocument.getDocument().getDocumentType())
                .containsOnly(DocumentType.FILE);
        assertThat(savedMessage.getDocuments())
                .allSatisfy(messageDocument -> assertThat(messageDocument.getDocument().getPoster()).isNull());
    }

    @Test
    void save_shouldThrowValidationException_whenMediaContentTypeIsMissing() {
        var messageDto = buildMessageDto(openChat.getId(), MessageType.MEDIA,
                createTestMessageDocumentDto("photo.png", 1024L, null));

        assertThatThrownBy(() -> messageService.save(messageDto, SENDER_USER_ID))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode",
                        MessageDocumentExceptionCode.DOCUMENT_CONTENT_TYPE_IS_NOT_ALLOWED);
    }

    @Test
    void save_shouldThrowValidationException_whenMessageHasTooManyDocuments() {
        var documents = IntStream.rangeClosed(0, MessageDocumentConstants.MAX_MESSAGE_DOCUMENTS)
                .mapToObj(index -> createTestMessageDocumentDto("file" + index + ".pdf", 1024L, "application/pdf"))
                .toArray(MessageDocumentDto[]::new);
        var messageDto = buildMessageDto(openChat.getId(), MessageType.FILE, documents);

        assertThatThrownBy(() -> messageService.save(messageDto, SENDER_USER_ID))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", MessageDocumentExceptionCode.TOO_MANY_DOCUMENTS);
    }

    @Test
    void save_shouldThrowValidationException_whenVideoIsTooLarge() {
        var messageDto = buildMessageDto(openChat.getId(), MessageType.MEDIA,
                createTestVideoMessageDocumentDto("clip.mp4", MessageDocumentConstants.MAX_VIDEO_SIZE + 1));

        assertThatThrownBy(() -> messageService.save(messageDto, SENDER_USER_ID))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", MessageDocumentExceptionCode.DOCUMENT_IS_TOO_LARGE);
    }

    @Test
    void save_shouldThrowValidationException_whenMediaContentTypeIsNotAllowed() {
        var messageDto = buildMessageDto(openChat.getId(), MessageType.MEDIA,
                createTestMessageDocumentDto("photo.pdf", 1024L, "application/pdf"));

        assertThatThrownBy(() -> messageService.save(messageDto, SENDER_USER_ID))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode",
                        MessageDocumentExceptionCode.DOCUMENT_CONTENT_TYPE_IS_NOT_ALLOWED);
    }

    @Test
    void save_shouldThrowValidationException_whenPosterContentTypeIsNotAllowed() {
        var documentDto = createTestVideoMessageDocumentDto("clip.mp4", 1024L);
        documentDto.setPosterContentType("image/gif");
        var messageDto = buildMessageDto(openChat.getId(), MessageType.MEDIA, documentDto);

        assertThatThrownBy(() -> messageService.save(messageDto, SENDER_USER_ID))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode",
                        MessageDocumentExceptionCode.DOCUMENT_CONTENT_TYPE_IS_NOT_ALLOWED);
    }

    @Test
    void setMessageDocumentProcessedAndSend_shouldProcessMessage_whenMultipartUploadIsCompleted() {
        mockMultipartUpload();
        var messageId = saveVideoMessage(LARGE_VIDEO_SIZE);
        var document = fetchFirstDocument(messageId);

        messageService.setMessageDocumentProcessedAndSend(createTestS3EventRecord(COMPLETE_MULTIPART_UPLOAD_EVENT,
                document.getS3ObjectName(), LARGE_VIDEO_SIZE - 1));
        entityManager.flush();
        entityManager.clear();

        var processedMessage = messageRepository.findById(messageId).orElseThrow();
        assertThat(processedMessage.getProcessed()).isTrue();
        assertThat(processedMessage.getProcessedAt()).isNotNull();
        var processedDocument = processedMessage.getDocuments().getFirst();
        assertThat(processedDocument.getProcessed()).isTrue();
        assertThat(processedDocument.getDocument().getSize()).isEqualTo(LARGE_VIDEO_SIZE - 1);
        assertThat(processedDocument.getDocument().getS3UploadId()).isNull();
        assertThat(chatRepository.findById(openChat.getId()).orElseThrow().getLastMessageId()).isEqualTo(messageId);
    }

    @Test
    void setMessageDocumentProcessedAndSend_shouldKeepProcessedAt_whenEventIsDuplicated() {
        var messageId = saveVideoMessage(1024L);
        var event = createTestS3EventRecord(PUT_EVENT, fetchFirstDocument(messageId).getS3ObjectName(), 1024L);
        messageService.setMessageDocumentProcessedAndSend(event);
        entityManager.flush();
        entityManager.clear();
        var processedAt = messageRepository.findById(messageId).orElseThrow().getProcessedAt();
        entityManager.clear();

        messageService.setMessageDocumentProcessedAndSend(event);
        entityManager.flush();
        entityManager.clear();

        assertThat(messageRepository.findById(messageId).orElseThrow().getProcessedAt())
                .isCloseTo(processedAt, within(1, ChronoUnit.MICROS));
    }

    @Test
    void setMessageDocumentProcessedAndSend_shouldKeepMessageUnprocessed_whenUploadedObjectIsTooLarge() {
        var messageId = saveVideoMessage(1024L);
        var objectName = fetchFirstDocument(messageId).getS3ObjectName();

        messageService.setMessageDocumentProcessedAndSend(createTestS3EventRecord(PUT_EVENT, objectName,
                MessageDocumentConstants.MAX_VIDEO_SIZE + 1));
        entityManager.flush();
        entityManager.clear();

        var message = messageRepository.findById(messageId).orElseThrow();
        assertThat(message.getProcessed()).isFalse();
        assertThat(message.getDocuments().getFirst().getProcessed()).isFalse();
    }

    @Test
    void setMessageDocumentProcessedAndSend_shouldIgnoreEvent_whenDocumentDoesNotBelongToMessage() {
        var messageId = saveVideoMessage(1024L);
        var objectName = "chats/%s/messages/%s/documents/%d/folder/clip.mp4"
                .formatted(openChat.getId(), messageId, Long.MAX_VALUE);

        messageService.setMessageDocumentProcessedAndSend(createTestS3EventRecord(PUT_EVENT, objectName, 1024L));
        entityManager.flush();
        entityManager.clear();

        assertThat(messageRepository.findById(messageId).orElseThrow().getProcessed()).isFalse();
    }

    @Test
    void completeDocumentUpload_shouldCompleteMultipartUpload_whenDocumentIsUploadedInParts() {
        mockMultipartUpload();
        var messageId = saveVideoMessage(LARGE_VIDEO_SIZE);
        var documentId = fetchFirstDocument(messageId).getId();
        var parts = List.of(DocumentUploadPartDto.builder().partNumber(1).eTag("etag").build());

        messageService.completeDocumentUpload(messageId, documentId, parts);

        verify(fileStorageService).completeMultipartUpload(argThat(document -> documentId.equals(document.getId())),
                eq(parts));
    }

    @Test
    void completeDocumentUpload_shouldThrowStateConflictException_whenDocumentIsNotUploadedInParts() {
        var messageId = saveVideoMessage(1024L);
        var documentId = fetchFirstDocument(messageId).getId();
        var parts = List.of(DocumentUploadPartDto.builder().partNumber(1).eTag("etag").build());

        assertThatThrownBy(() -> messageService.completeDocumentUpload(messageId, documentId, parts))
                .isInstanceOf(StateConflictException.class)
                .hasFieldOrPropertyWithValue("exceptionCode",
                        MessageDocumentExceptionCode.DOCUMENT_IS_NOT_UPLOADED_IN_PARTS);
    }

    @Test
    void completeDocumentUpload_shouldThrowEntityNotFoundException_whenDocumentDoesNotExist() {
        var messageId = saveVideoMessage(1024L);
        var parts = List.of(DocumentUploadPartDto.builder().partNumber(1).eTag("etag").build());

        assertThatThrownBy(() -> messageService.completeDocumentUpload(messageId, Long.MAX_VALUE, parts))
                .isInstanceOf(EntityNotFoundException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", MessageDocumentExceptionCode.DOCUMENT_DOES_NOT_EXIST);
    }

    @Test
    void deleteUnprocessedMessagesCreatedBefore_shouldDeleteOnlyUnprocessedMessagesWithDocuments() {
        var messageId = saveVideoMessage(1024L);

        var deletedCount = messageService.deleteUnprocessedMessagesCreatedBefore(ZonedDateTime.now().plusMinutes(1));
        entityManager.flush();
        entityManager.clear();

        assertThat(deletedCount).isEqualTo(1);
        assertThat(messageRepository.findById(messageId)).isEmpty();
        assertThat(messageRepository.findById(firstMessage.getId())).isPresent();
        assertThat(documentRepository.count()).isZero();
    }

    @Test
    void deleteUnprocessedMessagesCreatedBefore_shouldKeepMessages_whenTheyAreNewer() {
        var messageId = saveVideoMessage(1024L);

        var deletedCount = messageService.deleteUnprocessedMessagesCreatedBefore(ZonedDateTime.now().minusHours(1));
        entityManager.flush();
        entityManager.clear();

        assertThat(deletedCount).isZero();
        assertThat(messageRepository.findById(messageId)).isPresent();
    }

    private MessageDto buildMessageDto(UUID chatId, String content) {
        return MessageDto.builder()
                .temporaryId(UUID.randomUUID())
                .chat(UuidBaseInfoDto.builder().id(chatId).build())
                .content(content)
                .build();
    }

    private void mockMultipartUpload() {
        when(fileStorageService.requiresMultipartUpload(LARGE_VIDEO_SIZE)).thenReturn(true);
        when(fileStorageService.startMultipartUpload(any())).thenReturn(UPLOAD_ID);
    }

    private UUID saveVideoMessage(long size) {
        var messageDto = buildMessageDto(openChat.getId(), MessageType.MEDIA,
                createTestVideoMessageDocumentDto("clip.mp4", size));
        var messageId = messageService.save(messageDto, SENDER_USER_ID).getId();
        entityManager.flush();
        entityManager.clear();
        return messageId;
    }

    private Document fetchFirstDocument(UUID messageId) {
        var document = messageRepository.findById(messageId).orElseThrow().getDocuments().getFirst().getDocument();
        entityManager.clear();
        return document;
    }

    private MessageDto buildMessageDto(UUID chatId, MessageType type, MessageDocumentDto... documents) {
        return MessageDto.builder()
                .temporaryId(UUID.randomUUID())
                .chat(UuidBaseInfoDto.builder().id(chatId).build())
                .type(type)
                .documents(List.of(documents))
                .build();
    }

    private ChatMember fetchMember(Chat chat, Long userId) {
        return chat.getMembers().stream()
                .filter(member -> userId.equals(member.getUserId()))
                .findFirst()
                .orElseThrow();
    }
}
