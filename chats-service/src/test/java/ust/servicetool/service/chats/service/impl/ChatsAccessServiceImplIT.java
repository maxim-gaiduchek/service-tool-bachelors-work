package ust.servicetool.service.chats.service.impl;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import ust.servicetool.common.security.authentication.JwtAuthentication;
import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.security.service.SecurityProvider;
import ust.servicetool.common.services.domain.request.dto.ServiceRequestCommonDto;
import ust.servicetool.common.services.domain.request.dto.ServiceRequestUsersDto;
import ust.servicetool.common.services.domain.user.dto.ContactPersonCommonDto;
import ust.servicetool.common.services.domain.user.dto.UserBaseInfoCommonDto;
import ust.servicetool.service.chats.configuration.AbstractIntegrationTest;
import ust.servicetool.service.chats.domain.chat.Chat;
import ust.servicetool.service.chats.domain.chat.ChatType;
import ust.servicetool.service.chats.domain.chat.dto.ChatDto;
import ust.servicetool.service.chats.domain.chat.repository.ChatRepository;
import ust.servicetool.service.chats.domain.message.repository.MessageRepository;
import ust.servicetool.service.chats.domain.request.service.ServiceRequestService;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static ust.servicetool.service.chats.domain.chat.datafactory.ChatTestData.createTestChat;

class ChatsAccessServiceImplIT extends AbstractIntegrationTest {

    private static final Long CONTACT_PERSON_USER_ID = 1L;
    private static final Long COORDINATOR_USER_ID = 2L;
    private static final Long OTHER_USER_ID = 3L;
    private static final Long SERVICE_REQUEST_ID = 10L;

    @Autowired
    private ChatsAccessServiceImpl accessService;

    @Autowired
    private ChatRepository chatRepository;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private EntityManager entityManager;

    @MockitoBean
    private SecurityProvider securityProvider;

    @MockitoBean
    private ServiceRequestService serviceRequestService;

    private Chat groupChat;
    private Chat serviceRequestChat;

    @BeforeEach
    void setUp() {
        messageRepository.deleteAll();
        chatRepository.deleteAll();

        groupChat = chatRepository.save(createTestChat(ChatType.GROUP, "Group", null, false,
                CONTACT_PERSON_USER_ID, COORDINATOR_USER_ID));
        serviceRequestChat = chatRepository.save(createTestChat(ChatType.SERVICE_REQUEST, null, SERVICE_REQUEST_ID,
                false, CONTACT_PERSON_USER_ID, COORDINATOR_USER_ID));
        entityManager.flush();
        entityManager.clear();

        var serviceRequestUsers = ServiceRequestUsersDto.builder()
                .serviceRequest(ServiceRequestCommonDto.builder().id(SERVICE_REQUEST_ID).build())
                .createdByContactPerson(ContactPersonCommonDto.builder().id(CONTACT_PERSON_USER_ID).build())
                .serviceCoordinators(List.of(UserBaseInfoCommonDto.builder().id(COORDINATOR_USER_ID).build()))
                .build();
        when(serviceRequestService.getAllUsersRelatedToServiceRequest(SERVICE_REQUEST_ID))
                .thenReturn(serviceRequestUsers);
    }

    @Test
    void canCreateChat_shouldAllowWorker_whenChatIsGroup() {
        authorize(COORDINATOR_USER_ID, Role.ROLE_SERVICE_COORDINATOR);

        assertThat(accessService.canCreateChat(ChatDto.builder().type(ChatType.GROUP).build())).isTrue();
    }

    @Test
    void canCreateChat_shouldDenyContactPerson_whenChatIsPersonal() {
        authorize(CONTACT_PERSON_USER_ID, Role.ROLE_COMPANY_CONTACT_PERSON);

        assertThat(accessService.canCreateChat(ChatDto.builder().type(ChatType.PERSONAL).build())).isFalse();
    }

    @Test
    void canCreateServiceRequestChat_shouldAllowContactPerson_whenUserCreatedServiceRequest() {
        authorize(CONTACT_PERSON_USER_ID, Role.ROLE_COMPANY_CONTACT_PERSON);

        assertThat(accessService.canCreateServiceRequestChat(SERVICE_REQUEST_ID)).isTrue();
    }

    @Test
    void canCreateServiceRequestChat_shouldAllowAdmin_whenUserIsNotRelatedToServiceRequest() {
        authorize(OTHER_USER_ID, Role.ROLE_ADMIN);

        assertThat(accessService.canCreateServiceRequestChat(SERVICE_REQUEST_ID)).isTrue();
    }

    @Test
    void canCreateServiceRequestChat_shouldDenyCoordinator_whenUserIsNotRelatedToServiceRequest() {
        authorize(OTHER_USER_ID, Role.ROLE_SERVICE_COORDINATOR);

        assertThat(accessService.canCreateServiceRequestChat(SERVICE_REQUEST_ID)).isFalse();
    }

    @Test
    void canUpdateChat_shouldAllowMember_whenChatIsGroup() {
        authorize(CONTACT_PERSON_USER_ID, Role.ROLE_COMPANY_CONTACT_PERSON);

        assertThat(accessService.canUpdateChat(groupChat.getId())).isTrue();
    }

    @Test
    void canUpdateChat_shouldDenyNotMember_whenChatIsGroup() {
        authorize(OTHER_USER_ID, Role.ROLE_SERVICE_COORDINATOR);

        assertThat(accessService.canUpdateChat(groupChat.getId())).isFalse();
    }

    @Test
    void canUpdateChat_shouldAllowCoordinatorMember_whenChatIsServiceRequest() {
        authorize(COORDINATOR_USER_ID, Role.ROLE_SERVICE_COORDINATOR);

        assertThat(accessService.canUpdateChat(serviceRequestChat.getId())).isTrue();
    }

    @Test
    void canUpdateChat_shouldDenyContactPersonMember_whenChatIsServiceRequest() {
        authorize(CONTACT_PERSON_USER_ID, Role.ROLE_COMPANY_CONTACT_PERSON);

        assertThat(accessService.canUpdateChat(serviceRequestChat.getId())).isFalse();
    }

    @Test
    void canUpdateChat_shouldAllowServiceManager_whenUserIsNotMemberOfServiceRequestChat() {
        authorize(OTHER_USER_ID, Role.ROLE_SERVICE_MANAGER);

        assertThat(accessService.canUpdateChat(serviceRequestChat.getId())).isTrue();
    }

    @Test
    void hasAccessToServiceRequestChat_shouldAllowMember_withoutAskingRoot() {
        authorize(CONTACT_PERSON_USER_ID, Role.ROLE_COMPANY_CONTACT_PERSON);

        assertThat(accessService.hasAccessToServiceRequestChat(SERVICE_REQUEST_ID)).isTrue();
        verify(serviceRequestService, never()).hasAccessToServiceRequest(any(), any(), any());
    }

    @Test
    void hasAccessToServiceRequestChat_shouldAllowWorker_whenWorkerHasAccessToServiceRequest() {
        authorize(OTHER_USER_ID, Role.ROLE_SERVICE_COORDINATOR);
        when(serviceRequestService.hasAccessToServiceRequest(SERVICE_REQUEST_ID, OTHER_USER_ID,
                Set.of(Role.ROLE_SERVICE_COORDINATOR))).thenReturn(true);

        assertThat(accessService.hasAccessToServiceRequestChat(SERVICE_REQUEST_ID)).isTrue();
    }

    @Test
    void hasAccessToServiceRequestChat_shouldDenyWorker_whenWorkerHasNoAccessToServiceRequest() {
        authorize(OTHER_USER_ID, Role.ROLE_SERVICE_COORDINATOR);
        when(serviceRequestService.hasAccessToServiceRequest(SERVICE_REQUEST_ID, OTHER_USER_ID,
                Set.of(Role.ROLE_SERVICE_COORDINATOR))).thenReturn(false);

        assertThat(accessService.hasAccessToServiceRequestChat(SERVICE_REQUEST_ID)).isFalse();
    }

    @Test
    void hasAccessToServiceRequestChat_shouldDenyContactPerson_whenNotMember() {
        authorize(OTHER_USER_ID, Role.ROLE_COMPANY_CONTACT_PERSON);

        assertThat(accessService.hasAccessToServiceRequestChat(SERVICE_REQUEST_ID)).isFalse();
        verify(serviceRequestService, never()).hasAccessToServiceRequest(any(), any(), any());
    }

    private void authorize(Long userId, Role role) {
        var authentication = JwtAuthentication.builder()
                .userId(userId)
                .roles(Set.of(role))
                .authenticated(true)
                .build();
        when(securityProvider.fetchUserAuth()).thenReturn(authentication);
        when(securityProvider.fetchUserId()).thenReturn(userId);
    }
}
