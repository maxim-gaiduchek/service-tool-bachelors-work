package ust.servicetool.service.chats.controller.message;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.AbstractMockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;
import ust.servicetool.common.security.authentication.JwtAuthentication;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.services.document.domain.service.FileStorageService;
import ust.servicetool.service.chats.configuration.AbstractIntegrationTest;
import ust.servicetool.service.chats.domain.chat.ChatType;
import ust.servicetool.service.chats.domain.chat.repository.ChatRepository;
import ust.servicetool.service.chats.domain.message.Message;
import ust.servicetool.service.chats.domain.message.repository.MessageRepository;

import java.time.ZonedDateTime;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static ust.servicetool.service.chats.domain.chat.datafactory.ChatTestData.createTestChat;
import static ust.servicetool.service.chats.domain.message.datafactory.MessageTestData.createTestMessage;

class MessageControllerIT extends AbstractIntegrationTest {

    private static final String CONTEXT_PATH = "/chats";
    private static final String UPLOAD_URL = CONTEXT_PATH + "/chats/messages/%s/documents";
    private static final Long SENDER_USER_ID = 1L;
    private static final Long OTHER_MEMBER_USER_ID = 2L;
    private static final Long NOT_MEMBER_USER_ID = 3L;

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ChatRepository chatRepository;
    @Autowired
    private MessageRepository messageRepository;
    @Autowired
    private FileStorageService fileStorageService;
    @Autowired
    private EntityManager entityManager;

    private Message message;

    @BeforeEach
    void setUp() {
        messageRepository.deleteAll();
        chatRepository.deleteAll();
        var chat = chatRepository.save(createTestChat(ChatType.GROUP, "Group", null, false,
                SENDER_USER_ID, OTHER_MEMBER_USER_ID));
        var sender = chat.getMembers().stream()
                .filter(member -> SENDER_USER_ID.equals(member.getUserId()))
                .findFirst()
                .orElseThrow();
        message = messageRepository.save(createTestMessage(chat, sender, "Hello", ZonedDateTime.now()));
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void uploadMessageDocument_shouldReturnForbidden_whenUserIsMemberButNotSender() throws Exception {
        mockMvc.perform(as(OTHER_MEMBER_USER_ID, uploadRequest()))
                .andExpect(status().isForbidden());

        verify(fileStorageService, never()).upload(any(), anyLong(), anyString(), any(), anyString());
    }

    @Test
    void uploadMessageDocument_shouldReturnForbidden_whenUserIsNotMember() throws Exception {
        mockMvc.perform(as(NOT_MEMBER_USER_ID, uploadRequest()))
                .andExpect(status().isForbidden());

        verify(fileStorageService, never()).upload(any(), anyLong(), anyString(), any(), anyString());
    }

    private MockMultipartHttpServletRequestBuilder uploadRequest() {
        var file = new MockMultipartFile("file", "note.txt", MediaType.TEXT_PLAIN_VALUE, "text".getBytes());
        var dto = new MockMultipartFile("dto", "", MediaType.APPLICATION_JSON_VALUE,
                "{\"temporaryId\": \"%s\"}".formatted(UUID.randomUUID()).getBytes());
        return multipart(UPLOAD_URL.formatted(message.getId()))
                .file(file)
                .file(dto)
                .with(csrf());
    }

    private AbstractMockHttpServletRequestBuilder<?> as(Long userId,
                                                        AbstractMockHttpServletRequestBuilder<?> requestBuilder) {
        var jwtAuthentication = JwtAuthentication.builder()
                .authenticated(true)
                .userId(userId)
                .login("test-login")
                .roles(Set.of(Role.ROLE_SERVICE_COORDINATOR))
                .build();
        return requestBuilder
                .contextPath(CONTEXT_PATH)
                .with(authentication(jwtAuthentication));
    }
}
