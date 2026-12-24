package ust.servicetool.service.chats.domain.chat.service.impl;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ust.servicetool.common.security.service.SecurityProvider;
import ust.servicetool.common.services.domain.request.dto.ServiceRequestCommonDto;
import ust.servicetool.common.services.domain.request.dto.ServiceRequestUsersDto;
import ust.servicetool.common.services.domain.user.dto.ContactPersonCommonDto;
import ust.servicetool.common.services.domain.user.dto.UserBaseInfoCommonDto;
import ust.servicetool.common.services.exception.EntityNotFoundException;
import ust.servicetool.common.services.exception.StateConflictException;
import ust.servicetool.common.services.exception.ValidationException;
import ust.servicetool.service.chats.configuration.AbstractIntegrationTest;
import ust.servicetool.service.chats.domain.chat.Chat;
import ust.servicetool.service.chats.domain.chat.ChatMember;
import ust.servicetool.service.chats.domain.chat.ChatType;
import ust.servicetool.service.chats.domain.chat.dto.ChatDto;
import ust.servicetool.service.chats.domain.chat.dto.ChatMemberDto;
import ust.servicetool.service.chats.domain.chat.exception.code.ChatExceptionCode;
import ust.servicetool.service.chats.domain.chat.exception.code.ChatMemberExceptionCode;
import ust.servicetool.service.chats.domain.chat.repository.ChatRepository;
import ust.servicetool.service.chats.domain.chat.service.ChatProducer;
import ust.servicetool.service.chats.domain.message.repository.MessageRepository;
import ust.servicetool.service.chats.domain.request.service.ServiceRequestService;
import ust.servicetool.service.chats.domain.user.service.UserService;

import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.StreamSupport;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static ust.servicetool.service.chats.domain.chat.datafactory.ChatTestData.createTestChat;
import static ust.servicetool.service.chats.domain.message.datafactory.MessageTestData.createTestMessage;

class ChatServiceImplIT extends AbstractIntegrationTest {

    private static final Long CREATOR_USER_ID = 1L;
    private static final Long FIRST_USER_ID = 2L;
    private static final Long SECOND_USER_ID = 3L;
    private static final Long CONTACT_PERSON_USER_ID = 4L;
    private static final Long COORDINATOR_USER_ID = 5L;
    private static final Long MISSING_USER_ID = 999L;
    private static final Long SERVICE_REQUEST_ID = 10L;
    private static final Long OTHER_SERVICE_REQUEST_ID = 11L;
    private static final Set<Long> EXISTING_USER_IDS = Set.of(CREATOR_USER_ID, FIRST_USER_ID, SECOND_USER_ID,
            CONTACT_PERSON_USER_ID, COORDINATOR_USER_ID);
    private static final String GROUP_TITLE = "Group chat";

    @Autowired
    private ChatServiceImpl chatService;

    @Autowired
    private ChatRepository chatRepository;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private EntityManager entityManager;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private ServiceRequestService serviceRequestService;

    @MockitoBean
    private SecurityProvider securityProvider;

    @MockitoBean
    private ChatProducer chatProducer;

    private Chat personalChat;
    private Chat groupChat;
    private Chat serviceRequestChat;
    private Chat closedChat;

    @BeforeEach
    void setUp() {
        messageRepository.deleteAll();
        chatRepository.deleteAll();

        personalChat = chatRepository.save(createTestChat(ChatType.PERSONAL, null, null, false,
                CREATOR_USER_ID, FIRST_USER_ID));
        groupChat = chatRepository.save(createTestChat(ChatType.GROUP, GROUP_TITLE, null, false,
                CREATOR_USER_ID, FIRST_USER_ID, SECOND_USER_ID));
        serviceRequestChat = chatRepository.save(createTestChat(ChatType.SERVICE_REQUEST, null,
                OTHER_SERVICE_REQUEST_ID, false, CONTACT_PERSON_USER_ID, COORDINATOR_USER_ID));
        closedChat = chatRepository.save(createTestChat(ChatType.GROUP, GROUP_TITLE, null, true,
                CREATOR_USER_ID, FIRST_USER_ID));
        entityManager.flush();
        entityManager.clear();

        when(securityProvider.fetchUserId()).thenReturn(CREATOR_USER_ID);
        when(userService.getAllByIds(any())).thenAnswer(invocation -> {
            Iterable<Long> userIds = invocation.getArgument(0);
            return StreamSupport.stream(userIds.spliterator(), false)
                    .filter(EXISTING_USER_IDS::contains)
                    .map(userId -> UserBaseInfoCommonDto.builder().id(userId).build())
                    .toList();
        });
    }

    @Test
    void create_shouldCreatePersonalChat_whenOtherUserExists() {
        var result = chatService.create(buildChatDto(ChatType.PERSONAL, null, SECOND_USER_ID));
        entityManager.flush();
        entityManager.clear();

        var savedChat = chatRepository.findById(result.getId()).orElseThrow();
        assertThat(savedChat.getType()).isEqualTo(ChatType.PERSONAL);
        assertThat(savedChat.getClosed()).isFalse();
        assertThat(fetchMemberUserIds(savedChat)).containsExactlyInAnyOrder(CREATOR_USER_ID, SECOND_USER_ID);
    }

    @Test
    void create_shouldReturnExistingPersonalChat_whenChatBetweenUsersExists() {
        var result = chatService.create(buildChatDto(ChatType.PERSONAL, null, FIRST_USER_ID));

        assertThat(result.getId()).isEqualTo(personalChat.getId());
        assertThat(chatRepository.count()).isEqualTo(4);
    }

    @Test
    void create_shouldThrowValidationException_whenPersonalChatHasOnlyCreator() {
        var chatDto = buildChatDto(ChatType.PERSONAL, null, CREATOR_USER_ID);

        assertThatThrownBy(() -> chatService.create(chatDto))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", ChatExceptionCode.PERSONAL_CHAT_MEMBERS_ARE_INVALID);
    }

    @Test
    void create_shouldThrowValidationException_whenPersonalChatHasSeveralMembers() {
        var chatDto = buildChatDto(ChatType.PERSONAL, null, FIRST_USER_ID, SECOND_USER_ID);

        assertThatThrownBy(() -> chatService.create(chatDto))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", ChatExceptionCode.PERSONAL_CHAT_MEMBERS_ARE_INVALID);
    }

    @Test
    void create_shouldThrowValidationException_whenPersonalChatHasTitle() {
        var chatDto = buildChatDto(ChatType.PERSONAL, GROUP_TITLE, SECOND_USER_ID);

        assertThatThrownBy(() -> chatService.create(chatDto))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", ChatExceptionCode.CHAT_TITLE_CANNOT_BE_SET);
    }

    @Test
    void create_shouldThrowEntityNotFoundException_whenMemberUserDoesNotExist() {
        var chatDto = buildChatDto(ChatType.PERSONAL, null, MISSING_USER_ID);

        assertThatThrownBy(() -> chatService.create(chatDto))
                .isInstanceOf(EntityNotFoundException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", ChatMemberExceptionCode.CHAT_MEMBER_USER_DOES_NOT_EXIST);
    }

    @Test
    void create_shouldCreateGroupChatWithCreator_whenTitleAndMembersAreSet() {
        var result = chatService.create(buildChatDto(ChatType.GROUP, "  New group  ", FIRST_USER_ID,
                SECOND_USER_ID, CREATOR_USER_ID));
        entityManager.flush();
        entityManager.clear();

        var savedChat = chatRepository.findById(result.getId()).orElseThrow();
        assertThat(savedChat.getType()).isEqualTo(ChatType.GROUP);
        assertThat(savedChat.getTitle()).isEqualTo("New group");
        assertThat(fetchMemberUserIds(savedChat))
                .containsExactlyInAnyOrder(CREATOR_USER_ID, FIRST_USER_ID, SECOND_USER_ID);
    }

    @Test
    void create_shouldThrowValidationException_whenGroupChatTitleIsBlank() {
        var chatDto = buildChatDto(ChatType.GROUP, "   ", FIRST_USER_ID);

        assertThatThrownBy(() -> chatService.create(chatDto))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", ChatExceptionCode.GROUP_CHAT_TITLE_IS_EMPTY);
    }

    @Test
    void create_shouldThrowValidationException_whenGroupChatHasNoOtherMembers() {
        var chatDto = buildChatDto(ChatType.GROUP, GROUP_TITLE, CREATOR_USER_ID);

        assertThatThrownBy(() -> chatService.create(chatDto))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", ChatExceptionCode.GROUP_CHAT_MEMBERS_ARE_EMPTY);
    }

    @Test
    void create_shouldCreateServiceRequestChatWithRequestUsers_whenChatDoesNotExist() {
        mockServiceRequestUsers(SERVICE_REQUEST_ID);
        var chatDto = buildChatDto(ChatType.SERVICE_REQUEST, null, FIRST_USER_ID, COORDINATOR_USER_ID);
        chatDto.setServiceRequest(ServiceRequestCommonDto.builder().id(SERVICE_REQUEST_ID).build());

        var result = chatService.create(chatDto);
        entityManager.flush();
        entityManager.clear();

        var savedChat = chatRepository.findById(result.getId()).orElseThrow();
        assertThat(savedChat.getType()).isEqualTo(ChatType.SERVICE_REQUEST);
        assertThat(savedChat.getTitle()).isNull();
        assertThat(savedChat.getServiceRequestId()).isEqualTo(SERVICE_REQUEST_ID);
        assertThat(fetchMemberUserIds(savedChat))
                .containsExactlyInAnyOrder(CONTACT_PERSON_USER_ID, COORDINATOR_USER_ID, FIRST_USER_ID);
    }

    @Test
    void create_shouldCreateClosedServiceRequestChat_whenServiceRequestIsClosed() {
        mockServiceRequestUsers(SERVICE_REQUEST_ID, true);
        var chatDto = buildChatDto(ChatType.SERVICE_REQUEST, null);
        chatDto.setServiceRequest(ServiceRequestCommonDto.builder().id(SERVICE_REQUEST_ID).build());

        var result = chatService.create(chatDto);
        entityManager.flush();
        entityManager.clear();

        assertThat(chatRepository.findById(result.getId()).orElseThrow().getClosed()).isTrue();
    }

    @Test
    void joinServiceRequestChat_shouldAddMemberAndMarkLastMessageSeen_whenUserIsNotMember() {
        var chat = chatRepository.findById(serviceRequestChat.getId()).orElseThrow();
        var sender = chat.getMembers().getFirst();
        var processedAt = ZonedDateTime.now().minusMinutes(1).truncatedTo(ChronoUnit.MICROS);
        var message = messageRepository.save(createTestMessage(chat, sender, "Hello", processedAt));
        chat.setLastMessageId(message.getId());
        chatRepository.save(chat);
        entityManager.flush();
        entityManager.clear();

        chatService.joinServiceRequestChat(OTHER_SERVICE_REQUEST_ID, FIRST_USER_ID);
        entityManager.flush();
        entityManager.clear();

        var savedChat = chatRepository.findById(serviceRequestChat.getId()).orElseThrow();
        assertThat(fetchMemberUserIds(savedChat))
                .containsExactlyInAnyOrder(CONTACT_PERSON_USER_ID, COORDINATOR_USER_ID, FIRST_USER_ID);
        var addedMember = savedChat.getMembers().stream()
                .filter(member -> FIRST_USER_ID.equals(member.getUserId()))
                .findFirst()
                .orElseThrow();
        assertThat(addedMember.getLastSeenMessageId()).isEqualTo(message.getId());
    }

    @Test
    void joinServiceRequestChat_shouldKeepMembers_whenUserIsAlreadyMember() {
        chatService.joinServiceRequestChat(OTHER_SERVICE_REQUEST_ID, COORDINATOR_USER_ID);
        entityManager.flush();
        entityManager.clear();

        var savedChat = chatRepository.findById(serviceRequestChat.getId()).orElseThrow();
        assertThat(fetchMemberUserIds(savedChat))
                .containsExactlyInAnyOrder(CONTACT_PERSON_USER_ID, COORDINATOR_USER_ID);
        verifyNoInteractions(chatProducer);
    }

    @Test
    void create_shouldThrowValidationException_whenServiceRequestChatHasTitle() {
        var chatDto = buildChatDto(ChatType.SERVICE_REQUEST, GROUP_TITLE);
        chatDto.setServiceRequest(ServiceRequestCommonDto.builder().id(SERVICE_REQUEST_ID).build());

        assertThatThrownBy(() -> chatService.create(chatDto))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", ChatExceptionCode.CHAT_TITLE_CANNOT_BE_SET);
    }

    @Test
    void create_shouldThrowValidationException_whenServiceRequestChatAlreadyExists() {
        var chatDto = buildChatDto(ChatType.SERVICE_REQUEST, null);
        chatDto.setServiceRequest(ServiceRequestCommonDto.builder().id(OTHER_SERVICE_REQUEST_ID).build());

        assertThatThrownBy(() -> chatService.create(chatDto))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", ChatExceptionCode.SERVICE_REQUEST_CHAT_ALREADY_EXISTS);
    }

    @Test
    void create_shouldThrowValidationException_whenServiceRequestIsMissing() {
        var chatDto = buildChatDto(ChatType.SERVICE_REQUEST, null);

        assertThatThrownBy(() -> chatService.create(chatDto))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", ChatExceptionCode.SERVICE_REQUEST_IS_REQUIRED);
    }

    @Test
    void update_shouldChangeGroupChatTitle_whenTitleIsSet() {
        chatService.update(groupChat.getId(), ChatDto.builder().title(" Renamed ").build());
        entityManager.flush();
        entityManager.clear();

        assertThat(chatRepository.findById(groupChat.getId()).orElseThrow().getTitle()).isEqualTo("Renamed");
    }

    @Test
    void update_shouldThrowValidationException_whenGroupChatTitleIsBlank() {
        var chatDto = ChatDto.builder().title(" ").build();

        assertThatThrownBy(() -> chatService.update(groupChat.getId(), chatDto))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", ChatExceptionCode.GROUP_CHAT_TITLE_IS_EMPTY);
    }

    @Test
    void update_shouldThrowValidationException_whenMembersAreAddedToGroupChat() {
        var chatDto = buildChatDto(null, null, CONTACT_PERSON_USER_ID);

        assertThatThrownBy(() -> chatService.update(groupChat.getId(), chatDto))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", ChatExceptionCode.CHAT_MEMBERS_CANNOT_BE_ADDED);
    }

    @Test
    void update_shouldAddMembersAndMarkLastMessageSeen_whenMembersAreAddedToServiceRequestChat() {
        var chat = chatRepository.findById(serviceRequestChat.getId()).orElseThrow();
        var sender = chat.getMembers().getFirst();
        var processedAt = ZonedDateTime.now().minusMinutes(1).truncatedTo(ChronoUnit.MICROS);
        var message = messageRepository.save(createTestMessage(chat, sender, "Hello", processedAt));
        chat.setLastMessageId(message.getId());
        chatRepository.save(chat);
        entityManager.flush();
        entityManager.clear();

        chatService.update(serviceRequestChat.getId(), buildChatDto(null, null, FIRST_USER_ID,
                COORDINATOR_USER_ID));
        entityManager.flush();
        entityManager.clear();

        var savedChat = chatRepository.findById(serviceRequestChat.getId()).orElseThrow();
        assertThat(fetchMemberUserIds(savedChat))
                .containsExactlyInAnyOrder(CONTACT_PERSON_USER_ID, COORDINATOR_USER_ID, FIRST_USER_ID);
        var addedMember = savedChat.getMembers().stream()
                .filter(member -> FIRST_USER_ID.equals(member.getUserId()))
                .findFirst()
                .orElseThrow();
        assertThat(addedMember.getLastSeenMessageId()).isEqualTo(message.getId());
        assertThat(addedMember.getLastSeenMessageAt()).isCloseTo(processedAt, within(1, ChronoUnit.MICROS));
    }

    @Test
    void update_shouldThrowValidationException_whenServiceRequestChatTitleIsSet() {
        var chatDto = ChatDto.builder().title(GROUP_TITLE).build();

        assertThatThrownBy(() -> chatService.update(serviceRequestChat.getId(), chatDto))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", ChatExceptionCode.CHAT_TITLE_CANNOT_BE_SET);
    }

    @Test
    void update_shouldThrowValidationException_whenMembersAreAddedToPersonalChat() {
        var chatDto = buildChatDto(null, null, SECOND_USER_ID);

        assertThatThrownBy(() -> chatService.update(personalChat.getId(), chatDto))
                .isInstanceOf(ValidationException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", ChatExceptionCode.CHAT_MEMBERS_CANNOT_BE_ADDED);
    }

    @Test
    void update_shouldThrowStateConflictException_whenChatIsClosed() {
        var chatDto = ChatDto.builder().title("Renamed").build();

        assertThatThrownBy(() -> chatService.update(closedChat.getId(), chatDto))
                .isInstanceOf(StateConflictException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", ChatExceptionCode.CHAT_IS_CLOSED);
    }

    @Test
    void create_shouldThrowStateConflictException_whenMemberUserIsDeleted() {
        doReturn(List.of(UserBaseInfoCommonDto.builder().id(SECOND_USER_ID).deleted(true).build()))
                .when(userService).getAllByIds(any());
        var chatDto = buildChatDto(ChatType.GROUP, GROUP_TITLE, SECOND_USER_ID);

        assertThatThrownBy(() -> chatService.create(chatDto))
                .isInstanceOf(StateConflictException.class)
                .hasFieldOrPropertyWithValue("exceptionCode", ChatMemberExceptionCode.CHAT_MEMBER_USER_IS_DELETED);
    }

    @Test
    void processUserDeleted_shouldClosePersonalChatsOfUserAndKeepOtherChats() {
        chatService.processUserDeleted(FIRST_USER_ID);
        entityManager.flush();
        entityManager.clear();

        assertThat(chatRepository.findById(personalChat.getId()).orElseThrow().getClosed()).isTrue();
        assertThat(chatRepository.findById(groupChat.getId()).orElseThrow())
                .satisfies(chat -> {
                    assertThat(chat.getClosed()).isFalse();
                    assertThat(fetchMemberUserIds(chat)).contains(FIRST_USER_ID);
                });
        assertThat(chatRepository.findById(serviceRequestChat.getId()).orElseThrow().getClosed()).isFalse();
    }

    @Test
    void processUserDeleted_shouldNotChangeChats_whenUserHasNoChats() {
        chatService.processUserDeleted(MISSING_USER_ID);
        entityManager.flush();
        entityManager.clear();

        assertThat(chatRepository.findAll())
                .extracting(Chat::getClosed)
                .containsExactlyInAnyOrder(false, false, false, true);
    }

    @Test
    void updateServiceRequestChatClosed_shouldCloseChat_whenChatExists() {
        chatService.updateServiceRequestChatClosed(OTHER_SERVICE_REQUEST_ID, true);
        entityManager.flush();
        entityManager.clear();

        assertThat(chatRepository.findById(serviceRequestChat.getId()).orElseThrow().getClosed()).isTrue();
    }

    private ChatDto buildChatDto(ChatType type, String title, Long... memberUserIds) {
        var members = Arrays.stream(memberUserIds)
                .map(userId -> ChatMemberDto.builder()
                        .user(UserBaseInfoCommonDto.builder().id(userId).build())
                        .build())
                .toList();
        return ChatDto.builder()
                .type(type)
                .title(title)
                .members(members)
                .build();
    }

    private void mockServiceRequestUsers(Long serviceRequestId) {
        mockServiceRequestUsers(serviceRequestId, false);
    }

    private void mockServiceRequestUsers(Long serviceRequestId, boolean closed) {
        var contactPerson = ContactPersonCommonDto.builder().id(CONTACT_PERSON_USER_ID).build();
        var coordinators = List.of(
                UserBaseInfoCommonDto.builder().id(COORDINATOR_USER_ID).build(),
                UserBaseInfoCommonDto.builder().id(CONTACT_PERSON_USER_ID).build()
        );
        var serviceRequestUsers = ServiceRequestUsersDto.builder()
                .serviceRequest(ServiceRequestCommonDto.builder().id(serviceRequestId).build())
                .createdByContactPerson(contactPerson)
                .serviceCoordinators(coordinators)
                .closed(closed)
                .build();
        when(serviceRequestService.getAllUsersRelatedToServiceRequest(serviceRequestId))
                .thenReturn(serviceRequestUsers);
    }

    private Collection<Long> fetchMemberUserIds(Chat chat) {
        return chat.getMembers().stream()
                .map(ChatMember::getUserId)
                .toList();
    }
}
