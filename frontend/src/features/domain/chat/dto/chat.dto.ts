import { IdDto, type UUID } from 'features/common';

import { ChatType } from 'features/domain/chat';
import { ChatMemberDto } from 'features/domain/chat-member';
import { MessageDto } from 'features/domain/message';
import { ServiceRequestDto } from 'features/domain/service-request';

export interface ChatDto {
    id: UUID;
    title?: string;
    type: ChatType;
    serviceRequestId?: number;
    serviceRequest?: ServiceRequestDto;
    members: ChatMemberDto[];
    closed: boolean;
    lastMessageId?: UUID;
    lastMessage?: MessageDto;
    unread?: number;
    createdAt: string;
}

export interface CreateChatMemberDto {
    user: IdDto;
}

export interface CreateChatDto {
    type: ChatType;
    title?: string;
    serviceRequest?: IdDto;
    members?: CreateChatMemberDto[];
}

export interface UpdateChatDto {
    title?: string;
    members?: CreateChatMemberDto[];
}

export interface SendMessageChatDto {
    id: UUID;
}
