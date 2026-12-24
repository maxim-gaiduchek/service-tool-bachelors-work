package ust.servicetool.service.chats.domain.message.assembler;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ust.servicetool.common.security.service.SecurityProvider;
import ust.servicetool.common.services.document.domain.document.Document;
import ust.servicetool.common.services.document.domain.document.dto.DocumentUploadPartDto;
import ust.servicetool.common.services.document.domain.service.FileStorageService;
import ust.servicetool.common.services.domain.dto.UuidBaseInfoDto;
import ust.servicetool.common.services.domain.user.dto.UserBaseInfoCommonDto;
import ust.servicetool.service.chats.configuration.AbstractIntegrationTest;
import ust.servicetool.service.chats.domain.chat.Chat;
import ust.servicetool.service.chats.domain.chat.ChatMember;
import ust.servicetool.service.chats.domain.chat.ChatType;
import ust.servicetool.service.chats.domain.chat.repository.ChatRepository;
import ust.servicetool.service.chats.domain.message.Message;
import ust.servicetool.service.chats.domain.message.MessageType;
import ust.servicetool.service.chats.domain.message.dto.MessageDto;
import ust.servicetool.service.chats.domain.message.repository.MessageRepository;
import ust.servicetool.service.chats.domain.message.service.MessageService;
import ust.servicetool.service.chats.domain.user.service.UserService;

import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.StreamSupport;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static ust.servicetool.service.chats.domain.chat.datafactory.ChatTestData.createTestChat;
import static ust.servicetool.service.chats.domain.document.datafactory.MessageDocumentTestData.createTestVideoMessageDocumentDto;
import static ust.servicetool.service.chats.domain.message.datafactory.MessageTestData.createTestMessage;

class MessageDtoAssemblerIT extends AbstractIntegrationTest {

    private static final Long CURRENT_USER_ID = 1L;
    private static final Long OTHER_USER_ID = 2L;
    private static final int MESSAGES_COUNT = 6;
    private static final String POSTER_UPLOAD_URL = "https://storage/poster-upload";
    private static final String POSTER_URL = "https://storage/poster";

    @Autowired
    private MessageDtoAssembler messageDtoAssembler;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private ChatRepository chatRepository;

    @Autowired
    private MessageService messageService;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private SecurityProvider securityProvider;

    private final List<Message> messages = new ArrayList<>();

    @BeforeEach
    void setUp() {
        messageRepository.deleteAll();
        chatRepository.deleteAll();
        messages.clear();

        var chat = chatRepository.save(createTestChat(ChatType.GROUP, "Chat", null, false,
                CURRENT_USER_ID, OTHER_USER_ID));
        var currentMember = fetchMember(chat, CURRENT_USER_ID);
        var otherMember = fetchMember(chat, OTHER_USER_ID);
        var processedAt = ZonedDateTime.now().minusHours(1).truncatedTo(ChronoUnit.MICROS);
        for (int index = 0; index < MESSAGES_COUNT; index++) {
            var sender = index % 2 == 0 ? currentMember : otherMember;
            messages.add(messageRepository.save(createTestMessage(chat, sender, "Message " + index,
                    processedAt.plusMinutes(index))));
        }
        currentMember.setLastSeenMessageId(messages.get(2).getId());
        currentMember.setLastSeenMessageAt(messages.get(2).getProcessedAt());
        chatRepository.save(chat);
        entityManager.flush();
        entityManager.clear();

        when(securityProvider.fetchUserId()).thenReturn(CURRENT_USER_ID);
        when(userService.getAllByIds(any())).thenAnswer(invocation -> {
            Iterable<Long> userIds = invocation.getArgument(0);
            return StreamSupport.stream(userIds.spliterator(), false)
                    .map(userId -> UserBaseInfoCommonDto.builder().id(userId).firstName("User " + userId).build())
                    .toList();
        });
    }

    @Test
    void toDtos_shouldAssembleSenderSeenAndDocuments_whenMessagesAreLoaded() {
        var result = assemble(MESSAGES_COUNT);

        assertThat(result).hasSize(MESSAGES_COUNT);
        assertThat(result)
                .extracting(messageDto -> messageDto.getSender().getUser().getId())
                .containsExactly(CURRENT_USER_ID, OTHER_USER_ID, CURRENT_USER_ID, OTHER_USER_ID, CURRENT_USER_ID,
                        OTHER_USER_ID);
        assertThat(result)
                .extracting(MessageDto::getSeen)
                .containsExactly(true, true, true, false, true, false);
        assertThat(result).allSatisfy(messageDto -> assertThat(messageDto.getDocuments()).isEmpty());
    }

    @Test
    void toDtos_shouldNotIncreaseQueries_whenMoreMessagesAreAssembled() {
        var oneMessageQueries = countAssemblerQueries(1);
        var allMessagesQueries = countAssemblerQueries(MESSAGES_COUNT);

        assertThat(oneMessageQueries).isPositive();
        assertThat(allMessagesQueries).isEqualTo(oneMessageQueries);
    }

    @Test
    void toDtos_shouldResolveSeenPerChat_whenMessagesAreFromDifferentChats() {
        var otherChat = chatRepository.save(createTestChat(ChatType.GROUP, "Other chat", null, false,
                CURRENT_USER_ID, OTHER_USER_ID));
        var otherChatMessage = messageRepository.save(createTestMessage(otherChat,
                fetchMember(otherChat, OTHER_USER_ID), "Not seen", messages.getFirst().getProcessedAt()));
        entityManager.flush();
        entityManager.clear();
        var seenMessage = messageRepository.findById(messages.get(1).getId()).orElseThrow();
        var notSeenMessage = messageRepository.findById(otherChatMessage.getId()).orElseThrow();

        var result = messageDtoAssembler.toDtos(List.of(seenMessage, notSeenMessage));

        assertThat(result)
                .extracting(MessageDto::getSeen)
                .containsExactly(true, false);
    }

    @Test
    void messageDtoAssembler_shouldLeaveOnlyNotRequestedPartsEmpty_whenOnlySeenByIsRequested() {
        var message = messageRepository.findById(messages.getFirst().getId()).orElseThrow();

        var result = messageDtoAssembler.messageDtoAssembler(message)
                .withSeenBy()
                .assemble();

        assertThat(result.getSeenBy()).isNotNull();
        assertThat(result.getSender()).isNull();
        assertThat(result.getDocuments()).isNull();
        assertThat(result.getDocumentsCount()).isNull();
        assertThat(result.getSeen()).isNull();
    }

    @Test
    void messageDtoAssembler_shouldReturnNull_whenMessageIsNull() {
        assertThat(messageDtoAssembler.messageDtoAssembler(null).assemble()).isNull();
    }

    @Test
    void messageDtoAssembler_shouldReturnUploadPartsAndPosterLinks_whenVideoIsUploadedInParts() {
        var part = DocumentUploadPartDto.builder().partNumber(1).size(1024L).url("https://storage/part-1").build();
        when(fileStorageService.requiresMultipartUpload(anyLong())).thenReturn(true);
        when(fileStorageService.startMultipartUpload(any())).thenReturn("upload-id");
        when(fileStorageService.getUploadPartLinks(any())).thenReturn(List.of(part));
        when(fileStorageService.getUploadLink(any(Document.class))).thenReturn(POSTER_UPLOAD_URL);
        when(fileStorageService.getLink(any(Document.class))).thenAnswer(invocation -> {
            Document document = invocation.getArgument(0);
            return document == null ? null : POSTER_URL;
        });
        var chatId = messages.getFirst().getChat().getId();
        var messageDto = MessageDto.builder()
                .temporaryId(UUID.randomUUID())
                .chat(UuidBaseInfoDto.builder().id(chatId).build())
                .type(MessageType.MEDIA)
                .documents(List.of(createTestVideoMessageDocumentDto("clip.mp4", 1024L)))
                .build();
        var message = messageService.save(messageDto, CURRENT_USER_ID);

        var result = messageDtoAssembler.messageDtoAssembler(message)
                .withDocumentsAndUploadUrls()
                .assemble();

        var documentDto = result.getDocuments().getFirst();
        assertThat(documentDto.getUploadUrl()).isNull();
        assertThat(documentDto.getUploadParts()).containsExactly(part);
        assertThat(documentDto.getPosterUploadUrl()).isEqualTo(POSTER_UPLOAD_URL);
        assertThat(documentDto.getPosterUrl()).isEqualTo(POSTER_URL);
        assertThat(documentDto.getContentType()).isEqualTo("video/mp4");
        assertThat(documentDto.getDuration()).isEqualTo(12.5);
    }

    private List<MessageDto> assemble(int messagesCount) {
        var messageIds = messages.stream()
                .limit(messagesCount)
                .map(Message::getId)
                .toList();
        var loadedMessages = messageRepository.findAllById(messageIds).stream()
                .sorted((first, second) -> first.getProcessedAt().compareTo(second.getProcessedAt()))
                .toList();
        return messageDtoAssembler.toDtos(loadedMessages);
    }

    private long countAssemblerQueries(int messagesCount) {
        entityManager.clear();
        var messageIds = messages.stream()
                .limit(messagesCount)
                .map(Message::getId)
                .toList();
        var loadedMessages = messageRepository.findAllById(messageIds);
        var statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.clear();
        var result = messageDtoAssembler.toDtos(loadedMessages);
        assertThat(result).hasSize(messagesCount);
        return statistics.getPrepareStatementCount();
    }

    private ChatMember fetchMember(Chat chat, Long userId) {
        return chat.getMembers().stream()
                .filter(member -> userId.equals(member.getUserId()))
                .findFirst()
                .orElseThrow();
    }
}
