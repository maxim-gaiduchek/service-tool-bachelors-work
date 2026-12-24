import type { UUID } from 'features/common';

import { ChatHistoryType } from 'features/domain/chat';
import { DocumentType } from 'features/domain/document';
import { MessageDto, SendMessageDto } from 'features/domain/message';

export const MESSAGE_TYPES = ['TEXT', 'MEDIA', 'FILE', 'SYSTEM'] as const;

export type MessageType = (typeof MESSAGE_TYPES)[number];

export const MESSAGE_ACTION_TYPES = ['SEND', 'SEEN', 'EDIT', 'DELETE'] as const;

export type MessageActionType = (typeof MESSAGE_ACTION_TYPES)[number];

export type ChatMessage = MessageDto | SendMessageDto;

export type AttachmentMessageType = Extract<MessageType, 'MEDIA' | 'FILE'>;

export interface MessageDateGroup {
    date: string;
    messages: ChatMessage[];
}

export interface ChatHistoryPageParam {
    historyType: ChatHistoryType;
    offset?: string;
    latest?: boolean;
}

export interface ChatHistoryPage {
    messages: ChatMessage[];
    olderOffset?: string;
    newerOffset?: string;
    hasOlder: boolean;
    hasNewer: boolean;
    unreadMessageId?: UUID;
}

export interface MessageDocumentUploadProgress {
    percent: number;
    status: 'waiting' | 'uploading' | 'done' | 'error';
}

export const MAX_MESSAGE_ATTACHMENTS = 10;

export const IMAGE_ATTACHMENT_CONTENT_TYPES = [
    'image/png',
    'image/jpeg',
    'image/gif',
    'image/webp',
    'image/bmp',
    'image/avif',
];

export const VIDEO_ATTACHMENT_CONTENT_TYPES = [
    'video/mp4',
    'video/webm',
    'video/quicktime',
];

export const MEDIA_ATTACHMENTS_ACCEPT = [
    ...IMAGE_ATTACHMENT_CONTENT_TYPES,
    ...VIDEO_ATTACHMENT_CONTENT_TYPES,
].join(',');

// Mirrors chats-service MessageDocumentConstants
export const MAX_ATTACHMENT_SIZE: Record<DocumentType, number> = {
    IMAGE: 20 * 1024 * 1024,
    VIDEO: 2 * 1024 * 1024 * 1024,
    FILE: 512 * 1024 * 1024,
};

export const MAX_VIDEO_POSTER_SIZE = 2 * 1024 * 1024;

export interface ChatMessageActions {
    markSeen: (message: ChatMessage) => void;
    editMessage: (message: MessageDto, content: string | undefined) => boolean;
    deleteMessage: (message: MessageDto) => boolean;
    refreshDocuments: (message: MessageDto) => Promise<MessageDto | undefined>;
}
