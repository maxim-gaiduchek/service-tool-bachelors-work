import { UploadFile } from 'antd';
import { UUID } from 'node:crypto';

import { ChatDto, SendMessageChatDto } from 'features/domain/chat';
import {
    ChatMemberDto,
    SendMessageChatMemberDto,
} from 'features/domain/chat-member';
import { DocumentAccessType, DocumentType } from 'features/domain/document';
import { MessageActionType, MessageType } from 'features/domain/message';

export interface MessageDto {
    id: UUID;
    temporaryId?: UUID;
    sender: ChatMemberDto;
    chat: ChatDto;
    type: MessageType;
    content?: string;
    documents?: MessageDocumentDto[];
    documentsCount?: number;
    processedAt: string;
    processed: boolean;
    editedAt?: string;
    seen?: boolean;
    seenBy?: number[];
    actionType?: MessageActionType;
}

export interface SendMessageDto {
    temporaryId: UUID;
    sender: SendMessageChatMemberDto;
    chat: SendMessageChatDto;
    content?: string;
    documents?: SendMessageDocumentDto[];
    documentsCount?: number;
    type: MessageType;
    processedAt: string;
    processed: boolean;
    seen: boolean;
    seenBy: number[];
}

export interface EditMessageDto {
    id: UUID;
    content?: string;
}

export interface MessageDocumentDto {
    id: number;
    temporaryId?: UUID;
    name: string;
    fileName: string;
    size: number;
    documentType: DocumentType;
    accessType: DocumentAccessType;
    width?: number;
    height?: number;
    url: string;
    uploadUrl?: string;
    createdAt: string;
    file?: UploadFile;
}

export interface SendMessageDocumentDto {
    temporaryId: UUID;
    fileName: string;
    size: number;
    width?: number;
    height?: number;
}
