import { AttachmentDto } from 'features/domain/attachment';

export const isAttachmentDto = (
    value: unknown,
): value is AttachmentDto =>
    typeof value === 'object' &&
    value !== null &&
    'id' in value &&
    'serialNumber' in value &&
    'type' in value &&
    value.type === 'ATTACHMENT';
