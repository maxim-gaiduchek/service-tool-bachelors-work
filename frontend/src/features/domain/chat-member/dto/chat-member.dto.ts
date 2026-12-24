import type { UUID } from 'features/common';

import { UserDto } from 'features/domain/user';

export interface ChatMemberDto {
    id: number;
    chatId?: UUID;
    user: UserDto;
    lastSeenMessageId?: UUID;
    lastSeenMessageAt?: string;
}

export interface SendMessageChatMemberDto {
    user: UserDto;
}
