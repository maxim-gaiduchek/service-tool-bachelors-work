import { AttachmentsSearchParams } from 'features/domain/attachment';

export const attachmentKeysFactory = {
    all: () => ['attachments'] as const,
    attachments: (params: AttachmentsSearchParams | undefined) =>
        [...attachmentKeysFactory.all(), params] as const,
    details: () => ['attachment'] as const,
    attachment: (id: number | undefined) =>
        [...attachmentKeysFactory.details(), id] as const,
};
