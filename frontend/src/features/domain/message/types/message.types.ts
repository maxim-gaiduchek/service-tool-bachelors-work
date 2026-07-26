export const MESSAGE_TYPES = ['TEXT', 'SYSTEM', 'FILE'] as const;

export type MessageType = (typeof MESSAGE_TYPES)[number];

export const MESSAGE_ACTION_TYPES = ['SEND', 'SEEN', 'EDIT', 'DELETE'] as const;

export type MessageActionType = (typeof MESSAGE_ACTION_TYPES)[number];
