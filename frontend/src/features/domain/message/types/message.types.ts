import { MessageDto, SendMessageDto } from 'features/domain/message';

export const MESSAGE_TYPES = ['TEXT', 'IMAGE', 'FILE', 'SYSTEM'] as const;

export type MessageType = (typeof MESSAGE_TYPES)[number];

export const MESSAGE_ACTION_TYPES = ['SEND', 'SEEN', 'EDIT', 'DELETE'] as const;

export type MessageActionType = (typeof MESSAGE_ACTION_TYPES)[number];

export type ChatMessage = MessageDto | SendMessageDto;

export interface MessageDateGroup {
    date: string;
    messages: ChatMessage[];
}
