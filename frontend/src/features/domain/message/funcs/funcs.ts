import { UploadFile } from 'antd';
import { UUID } from 'node:crypto';

import { isArrayOf } from 'features/common';
import dayjs from 'features/dates';
import { getBase64FromFile, getImageDimensions } from 'features/files';

import { DocumentType } from 'features/domain/document';
import {
    ChatMessage,
    MessageDateGroup,
    MessageDocumentDto,
    MessageDto,
    SendMessageDocumentDto,
} from 'features/domain/message';
import { compareDates } from 'features/domain/user';

const getMessageKey = (message: ChatMessage): string =>
    message.temporaryId ?? message.id;

export const mergeMessages = (
    current: ChatMessage[],
    incoming: ChatMessage[],
): ChatMessage[] => {
    const messages = new Map<string, ChatMessage>();

    current.forEach((message) => {
        messages.set(getMessageKey(message), message);
    });

    incoming.forEach((message) => {
        messages.set(getMessageKey(message), message);
    });

    return [...messages.values()].sort((a, b) =>
        compareDates(a.processedAt, b.processedAt),
    );
};

export const groupMessagesByDate = (
    messages: ChatMessage[],
): MessageDateGroup[] => {
    const groups = new Map<string, ChatMessage[]>();

    messages.forEach((message) => {
        const date = dayjs(message.processedAt).format('YYYY-MM-DD');

        const group = groups.get(date);

        if (group) {
            group.push(message);
        } else {
            groups.set(date, [message]);
        }
    });

    return [...groups.entries()].map(([date, groupMessages]) => ({
        date,
        messages: groupMessages,
    }));
};

export const getUnreadMessageId = (messages: ChatMessage[]): UUID | undefined =>
    messages.find(
        (message): message is MessageDto => 'id' in message && !message.seen,
    )?.id;

export const mapUploadFilesToMessageDocuments = async (
    files: UploadFile[],
    documentType: DocumentType,
): Promise<MessageDocumentDto[]> =>
    Promise.all(
        files.map(async (file) => {
            const baseDocument = {
                temporaryId: crypto.randomUUID(),
                name: file.name,
                fileName: file.name,
                size: file.size ?? 0,
                documentType,
                url: file.url ?? file.thumbUrl ?? '',
                createdAt: dayjs().toISOString(),
                file,
            } as MessageDocumentDto;

            if (documentType !== 'IMAGE' || !file.originFileObj) {
                return baseDocument;
            }

            const [url, dimensions] = await Promise.all([
                getBase64FromFile(file.originFileObj),
                getImageDimensions(file.originFileObj),
            ]);

            return {
                ...baseDocument,
                url,
                width: dimensions.width,
                height: dimensions.height,
            };
        }),
    );

export const mapMessageDocumentsFilesToSendMessageDocuments = (
    documents: MessageDocumentDto[],
): SendMessageDocumentDto[] =>
    documents.map(({ temporaryId, fileName, size, width, height }) => ({
        temporaryId: temporaryId || crypto.randomUUID(),
        fileName,
        size,
        width,
        height,
    }));

export const isPersistedMessage = (
    message: ChatMessage,
): message is MessageDto => 'id' in message;

export const isMessageDocument = (
    value: unknown,
): value is MessageDocumentDto => {
    if (!value || typeof value !== 'object') {
        return false;
    }
    return (
        'id' in value &&
        typeof value.id === 'number' &&
        'name' in value &&
        typeof value.name === 'string' &&
        'fileName' in value &&
        typeof value.fileName === 'string' &&
        'size' in value &&
        typeof value.size === 'number' &&
        'documentType' in value &&
        typeof value.documentType === 'string' &&
        'accessType' in value &&
        typeof value.accessType === 'string' &&
        'url' in value &&
        typeof value.url === 'string' &&
        'createdAt' in value &&
        typeof value.createdAt === 'string'
    );
};

export const isSendMessageDocument = (
    value: unknown,
): value is SendMessageDocumentDto => {
    if (!value || typeof value !== 'object') {
        return false;
    }
    return (
        'fileName' in value &&
        typeof value.fileName === 'string' &&
        'size' in value &&
        typeof value.size === 'number' &&
        'temporaryId' in value &&
        typeof value.temporaryId === 'string'
    );
};

export const isMessageDocumentArray = (
    value: unknown,
): value is MessageDocumentDto[] => isArrayOf(value, isMessageDocument);

export const isSendMessageDocumentArray = (
    value: unknown,
): value is SendMessageDocumentDto[] => isArrayOf(value, isSendMessageDocument);
