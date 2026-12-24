import { UserDto } from 'features/domain/user';

export const CHAT_TYPES = ['SERVICE_REQUEST', 'GROUP', 'PERSONAL'] as const;

export type ChatType = (typeof CHAT_TYPES)[number];

export type ChatHistoryType = 'CURRENT' | 'OLDER' | 'NEWER';

export type ChatsTab = 'ALL' | ChatType | 'CLOSED';

export interface ChatsFilter {
    tab: ChatsTab;
    title?: string;
}

export interface ChatFormValues {
    type: ChatType;
    title?: string;
    members?: UserDto[];
    member?: UserDto;
    serviceRequestId?: number;
}
