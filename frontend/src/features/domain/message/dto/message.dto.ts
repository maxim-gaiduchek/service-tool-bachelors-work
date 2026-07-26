import { ChatDto } from 'features/domain/chat';
import { ChatMemberDto } from 'features/domain/chat-member';
import { MessageActionType, MessageType } from 'features/domain/message';
import { UUID } from 'node:crypto';

export interface MessageDto {
    id: UUID;
    temporaryId?: UUID;
    sender: ChatMemberDto;
    chat: ChatDto;
    type: MessageType;
    content?: string;
    images?: string[];
    files?: string[];
    createdAt: string;
    editedAt?: string;
    seen?: boolean;
    seenBy?: number[];
    actionType?: MessageActionType;
}

export interface SendMessageDto {
    temporaryId: UUID;
    sender: ChatMemberDto;
    chat: ChatDto;
    content: string;
    seen: boolean;
    seenBy: number[];
}
