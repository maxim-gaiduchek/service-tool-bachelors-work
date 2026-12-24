package ust.servicetool.service.chats.service;

import ust.servicetool.common.security.service.AccessService;
import ust.servicetool.service.chats.domain.chat.Chat;
import ust.servicetool.service.chats.domain.chat.dto.ChatDto;

import java.security.Principal;
import java.util.UUID;

public interface ChatsAccessService extends AccessService {

    boolean isAuthenticatedUserIdByMessage(UUID messageId, Principal principal);

    boolean hasAccessToChat(UUID chatId);

    boolean hasAccessToChat(Chat chat);

    boolean hasAccessToChat(UUID chatId, Principal principal);

    boolean hasAccessToChat(Chat chat, Principal principal);

    boolean hasAccessToChatByMessage(UUID messageId);

    boolean hasAccessToChatByMessage(UUID messageId, Principal principal);

    boolean isAuthorizedUserPresentInServiceRequest(Long serviceRequestId);

    boolean hasAccessToServiceRequestChat(Long serviceRequestId);

    boolean canCreateChat(ChatDto chatDto);

    boolean canCreateServiceRequestChat(Long serviceRequestId);

    boolean canUpdateChat(UUID chatId);
}
