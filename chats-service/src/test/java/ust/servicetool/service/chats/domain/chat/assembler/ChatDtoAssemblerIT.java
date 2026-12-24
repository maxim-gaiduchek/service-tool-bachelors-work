package ust.servicetool.service.chats.domain.chat.assembler;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ust.servicetool.common.security.service.SecurityProvider;
import ust.servicetool.common.services.domain.user.dto.UserBaseInfoCommonDto;
import ust.servicetool.service.chats.configuration.AbstractIntegrationTest;
import ust.servicetool.service.chats.domain.chat.Chat;
import ust.servicetool.service.chats.domain.chat.ChatMember;
import ust.servicetool.service.chats.domain.chat.ChatType;
import ust.servicetool.service.chats.domain.chat.dto.ChatDto;
import ust.servicetool.service.chats.domain.chat.dto.ChatMemberDto;
import ust.servicetool.service.chats.domain.chat.repository.ChatRepository;
import ust.servicetool.service.chats.domain.message.repository.MessageRepository;
import ust.servicetool.service.chats.domain.user.service.UserService;

import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static ust.servicetool.service.chats.domain.chat.datafactory.ChatTestData.createTestChat;
import static ust.servicetool.service.chats.domain.message.datafactory.MessageTestData.createTestMessage;

class ChatDtoAssemblerIT extends AbstractIntegrationTest {

    private static final Long CURRENT_USER_ID = 1L;
    private static final Long FIRST_USER_ID = 2L;
    private static final Long SECOND_USER_ID = 3L;
    private static final int CHATS_COUNT = 4;

    @Autowired
    private ChatDtoAssembler chatDtoAssembler;

    @Autowired
    private ChatRepository chatRepository;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private SecurityProvider securityProvider;

    private final List<Chat> chats = new ArrayList<>();

    @BeforeEach
    void setUp() {
        messageRepository.deleteAll();
        chatRepository.deleteAll();
        chats.clear();

        var processedAt = ZonedDateTime.now().minusHours(1).truncatedTo(ChronoUnit.MICROS);
        for (int index = 0; index < CHATS_COUNT; index++) {
            var chat = chatRepository.save(createTestChat(ChatType.GROUP, "Chat " + index, null, false,
                    CURRENT_USER_ID, FIRST_USER_ID, SECOND_USER_ID));
            var sender = fetchMember(chat, FIRST_USER_ID);
            messageRepository.save(createTestMessage(chat, sender, "First " + index, processedAt));
            var lastMessage = messageRepository.save(createTestMessage(chat, sender, "Last " + index,
                    processedAt.plusMinutes(1)));
            chat.setLastMessageId(lastMessage.getId());
            chats.add(chatRepository.save(chat));
        }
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
    void toDtos_shouldAssembleMembersLastMessageAndUnread_whenChatsAreLoaded() {
        var loadedChats = chatRepository.findAllById(chats.stream().map(Chat::getId).toList());

        var result = chatDtoAssembler.toDtos(loadedChats);

        assertThat(result).hasSize(CHATS_COUNT);
        assertThat(result).allSatisfy(chatDto -> {
            assertThat(chatDto.getMembers())
                    .extracting(member -> member.getUser().getId())
                    .containsExactlyInAnyOrder(CURRENT_USER_ID, FIRST_USER_ID, SECOND_USER_ID);
            assertThat(chatDto.getLastMessage().getContent()).startsWith("Last");
            assertThat(chatDto.getLastMessage().getSender().getUser().getId()).isEqualTo(FIRST_USER_ID);
            assertThat(chatDto.getUnread()).isEqualTo(2L);
        });
        verify(userService, times(1)).getAllByIds(any());
    }

    @Test
    void toDtos_shouldNotIncreaseQueries_whenMoreChatsAreAssembled() {
        var oneChatQueries = countAssemblerQueries(1);
        var allChatsQueries = countAssemblerQueries(CHATS_COUNT);

        assertThat(oneChatQueries).isPositive();
        assertThat(allChatsQueries).isEqualTo(oneChatQueries);
    }

    @Test
    void toDtosByMembers_shouldCountUnreadForEveryMember_whenChatIsAssembled() {
        var chat = chatRepository.findById(chats.getFirst().getId()).orElseThrow();
        var member = fetchMember(chat, SECOND_USER_ID);
        member.setLastSeenMessageId(chat.getLastMessageId());
        member.setLastSeenMessageAt(ZonedDateTime.now());
        chatRepository.save(chat);
        entityManager.flush();
        entityManager.clear();

        var statistics = fetchStatistics();
        var result = chatDtoAssembler.toDtosByMembers(chatRepository.findById(chat.getId()).orElseThrow());
        var queries = statistics.getPrepareStatementCount();

        var unreadByUser = result.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, entry -> entry.getValue().getUnread()));
        assertThat(unreadByUser).containsOnly(
                Map.entry(CURRENT_USER_ID, 2L),
                Map.entry(FIRST_USER_ID, 0L),
                Map.entry(SECOND_USER_ID, 0L)
        );
        assertThat(result.get(CURRENT_USER_ID).getMembers())
                .extracting(ChatMemberDto::getId)
                .hasSize(3);
        assertThat(queries).isLessThanOrEqualTo(countAssemblerQueries(1) + 2);
    }

    private long countAssemblerQueries(int chatsCount) {
        entityManager.clear();
        var chatIds = chats.stream()
                .limit(chatsCount)
                .map(Chat::getId)
                .toList();
        var loadedChats = chatRepository.findAllById(chatIds);
        var statistics = fetchStatistics();
        List<ChatDto> result = chatDtoAssembler.toDtos(loadedChats);
        assertThat(result).hasSize(chatsCount);
        return statistics.getPrepareStatementCount();
    }

    private Statistics fetchStatistics() {
        var statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.clear();
        return statistics;
    }

    private ChatMember fetchMember(Chat chat, Long userId) {
        return chat.getMembers().stream()
                .collect(Collectors.toMap(ChatMember::getUserId, Function.identity()))
                .get(userId);
    }
}
