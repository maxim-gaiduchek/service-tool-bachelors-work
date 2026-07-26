export const CHAT_TYPES = ['SERVICE_REQUEST', 'PRIVATE', 'GROUP'] as const;

export type ChatType = (typeof CHAT_TYPES)[number];

export type ChatHistoryType = 'CURRENT' | 'OLDER' | 'NEWER';
