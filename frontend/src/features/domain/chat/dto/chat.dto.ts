import { IdDto } from 'features/common';
import { ChatType } from 'features/domain/chat';
import { ChatMemberDto } from 'features/domain/chat-member';
import { MessageDto } from 'features/domain/message';
import { ServiceRequestDto } from 'features/domain/service-request';
import { UUID } from 'node:crypto';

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

export interface CreateServiceRequestChat {
    serviceRequest: IdDto;
}

export interface SendMessageChatDto {
    id: UUID;
}
