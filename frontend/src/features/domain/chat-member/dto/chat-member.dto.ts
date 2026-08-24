import { UserDto } from 'features/domain/user';
import { UUID } from 'node:crypto';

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
