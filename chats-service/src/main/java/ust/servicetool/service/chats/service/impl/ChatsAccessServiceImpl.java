package ust.servicetool.service.chats.service.impl;

import ust.servicetool.common.security.domain.Role;
import ust.servicetool.common.security.service.AccessService;
import ust.servicetool.common.security.service.SecurityProvider;
import ust.servicetool.common.services.domain.request.dto.ServiceRequestCommonDto;
import ust.servicetool.service.chats.domain.chat.Chat;
import ust.servicetool.service.chats.domain.chat.ChatType;
import ust.servicetool.service.chats.domain.chat.dto.ChatDto;
import ust.servicetool.service.chats.domain.chat.service.ChatService;
import ust.servicetool.service.chats.domain.chat.utils.ChatUtils;
import ust.servicetool.service.chats.domain.message.service.MessageService;
import ust.servicetool.service.chats.domain.request.service.ServiceRequestService;
import ust.servicetool.service.chats.service.ChatsAccessService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.Principal;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service("accessService")
@RequiredArgsConstructor
public class ChatsAccessServiceImpl implements ChatsAccessService {

    private final AccessService commonAccessService;
    private final SecurityProvider securityProvider;
    private final ChatService chatService;
    private final ServiceRequestService serviceRequestService;
    private final MessageService messageService;

    @Override
    public boolean isAuthenticatedUserId(Long userId) {
        return commonAccessService.isAuthenticatedUserId(userId);
    }

    @Override
    public boolean isAuthenticatedUserId(Long userId, Principal principal) {
        return commonAccessService.isAuthenticatedUserId(userId, principal);
    }

    @Override
    @Transactional
    public boolean isAuthenticatedUserIdByMessage(UUID messageId, Principal principal) {
        var message = messageService.getByIdOrThrow(messageId);
        return isAuthenticatedUserId(message.getSender().getUserId(), principal);
    }

    @Override
    public boolean isAdmin() {
        return commonAccessService.isAdmin();
    }

    @Override
    public boolean isWorker() {
        return commonAccessService.isWorker();
    }

    @Override
    public boolean isServiceManager() {
        return commonAccessService.isServiceManager();
    }

    @Override
    public boolean isServiceCoordinator() {
        return commonAccessService.isServiceCoordinator();
    }

    @Override
    public boolean isContactPerson() {
        return commonAccessService.isContactPerson();
    }

    @Override
    public boolean hasAnyRole(Role... roles) {
        return commonAccessService.hasAnyRole(roles);
    }

    @Override
    public boolean hasAnyRole(Set<Role> userRoles, Role... roles) {
        return commonAccessService.hasAnyRole(userRoles, roles);
    }

    @Override
    public boolean hasAccessToChat(UUID chatId) {
        var chat = chatService.getByIdOrThrow(chatId);
        return hasAccessToChat(chat);
    }

    @Override
    public boolean hasAccessToChat(Chat chat) {
        var userId = securityProvider.fetchUserId();
        return ChatUtils.fetchChatMemberOptional(chat, userId)
                .isPresent();
    }

    @Override
    @Transactional
    public boolean hasAccessToChat(UUID chatId, Principal principal) {
        var chat = chatService.getByIdOrThrow(chatId);
        return hasAccessToChat(chat, principal);
    }

    @Transactional
    @Override
    public boolean hasAccessToChat(Chat chat, Principal principal) {
        var userId = securityProvider.fetchUserId(principal);
        return ChatUtils.fetchChatMemberOptional(chat, userId)
                .isPresent();
    }

    @Override
    @Transactional
    public boolean hasAccessToChatByMessage(UUID messageId) {
        var message = messageService.getByIdOrThrow(messageId);
        return hasAccessToChat(message.getChat());
    }

    @Override
    @Transactional
    public boolean hasAccessToChatByMessage(UUID messageId, Principal principal) {
        var message = messageService.getByIdOrThrow(messageId);
        return hasAccessToChat(message.getChat(), principal);
    }

    @Override
    public boolean isAuthorizedUserPresentInServiceRequest(Long serviceRequestId) {
        var serviceRequestUsers = serviceRequestService.getAllUsersRelatedToServiceRequest(serviceRequestId);
        var userId = securityProvider.fetchUserId();
        return Objects.equals(serviceRequestUsers.getCreatedByContactPerson().getId(), userId) ||
               serviceRequestUsers.getServiceCoordinators().stream()
                       .anyMatch(serviceCoordinator -> Objects.equals(serviceCoordinator.getId(), userId));
    }

    @Override
    public boolean canCreateChat(ChatDto chatDto) {
        if (chatDto.getType() == null) {
            return true;
        }
        return switch (chatDto.getType()) {
            case PERSONAL, GROUP -> isWorker();
            case SERVICE_REQUEST -> Optional.ofNullable(chatDto.getServiceRequest())
                    .map(ServiceRequestCommonDto::getId)
                    .map(this::canCreateServiceRequestChat)
                    .orElse(true);
        };
    }

    @Override
    public boolean canCreateServiceRequestChat(Long serviceRequestId) {
        return isAdmin() || isServiceManager() || isAuthorizedUserPresentInServiceRequest(serviceRequestId);
    }

    @Override
    @Transactional
    public boolean canUpdateChat(UUID chatId) {
        var chat = chatService.getByIdOrThrow(chatId);
        if (ChatType.SERVICE_REQUEST.equals(chat.getType())) {
            return isAdmin() || isServiceManager() || (isServiceCoordinator() && hasAccessToChat(chat));
        }
        return hasAccessToChat(chat);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasAccessToServiceRequestChat(Long serviceRequestId) {
        var userId = securityProvider.fetchUserId();
        var chat = chatService.getByServiceRequestIdOrThrow(serviceRequestId);
        if (ChatUtils.fetchChatMemberOptional(chat, userId).isPresent()) {
            return true;
        }
        return isWorker() && serviceRequestService.hasAccessToServiceRequest(serviceRequestId, userId,
                securityProvider.fetchUserAuth().getRoles());
    }
}
