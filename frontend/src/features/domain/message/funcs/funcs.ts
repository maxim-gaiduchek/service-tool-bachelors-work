import { UploadFile } from 'antd';

import { isArrayOf } from 'features/common';
import dayjs from 'features/dates';
import {
    getBase64FromFile,
    getImageDimensions,
    getVideoMetadata,
} from 'features/files';

import { DocumentType } from 'features/domain/document';
import {
    AttachmentMessageType,
    ChatHistoryPage,
    ChatMessage,
    IMAGE_ATTACHMENT_CONTENT_TYPES,
    MAX_ATTACHMENT_SIZE,
    MAX_VIDEO_POSTER_SIZE,
    MessageDateGroup,
    MessageDocumentDto,
    MessageDto,
    SendMessageDocumentDto,
    VIDEO_ATTACHMENT_CONTENT_TYPES,
} from 'features/domain/message';
import { compareDates } from 'features/domain/user';

export const getMessageKey = (message: ChatMessage): string =>
    message.temporaryId ?? message.id;

export const isPersistedMessage = (
    message: ChatMessage,
): message is MessageDto => 'id' in message;

export const isSameMessage = (a: ChatMessage, b: ChatMessage) =>
    (isPersistedMessage(a) && isPersistedMessage(b) && a.id === b.id) ||
    (!!a.temporaryId && a.temporaryId === b.temporaryId);

const DOCUMENT_LINK_LIFETIME_MS = 9 * 60 * 1000;

export const hasLocalDocuments = (message: ChatMessage) =>
    isMessageDocumentArray(message.documents) &&
    message.documents.some(({ file }) => file);

export const areDocumentLinksExpired = (message: ChatMessage) =>
    isPersistedMessage(message) &&
    !hasLocalDocuments(message) &&
    Date.now() - (message.receivedAt ?? 0) > DOCUMENT_LINK_LIFETIME_MS;

export const compareMessages = (a: ChatMessage, b: ChatMessage) =>
    compareDates(a.processedAt, b.processedAt);

export const flattenChatHistoryPages = (
    pages: ChatHistoryPage[] | undefined,
): ChatMessage[] => {
    const messages = new Map<string, ChatMessage>();
    pages?.forEach((page) =>
        page.messages.forEach((message) =>
            messages.set(getMessageKey(message), message),
        ),
    );
    return [...messages.values()];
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

export const getMediaDocumentType = (
    contentType: string | undefined,
): DocumentType | undefined => {
    const type = contentType?.toLowerCase() ?? '';
    if (IMAGE_ATTACHMENT_CONTENT_TYPES.includes(type)) {
        return 'IMAGE';
    }
    if (VIDEO_ATTACHMENT_CONTENT_TYPES.includes(type)) {
        return 'VIDEO';
    }
    return undefined;
};

export const getAttachmentDocumentType = (
    file: Pick<File, 'type'>,
    messageType: AttachmentMessageType,
): DocumentType | undefined =>
    messageType === 'MEDIA' ? getMediaDocumentType(file.type) : 'FILE';

export const isAttachmentTooLarge = (
    file: Pick<File, 'type' | 'size'>,
    messageType: AttachmentMessageType,
) => {
    const documentType = getAttachmentDocumentType(file, messageType);
    return !!documentType && file.size > MAX_ATTACHMENT_SIZE[documentType];
};

const mapImageFileToMessageDocument = async (
    document: MessageDocumentDto,
    file: File,
): Promise<MessageDocumentDto> => {
    const [url, dimensions] = await Promise.all([
        getBase64FromFile(file),
        getImageDimensions(file).catch(() => undefined),
    ]);
    return {
        ...document,
        url,
        width: dimensions?.width || undefined,
        height: dimensions?.height || undefined,
    };
};

const mapVideoFileToMessageDocument = async (
    document: MessageDocumentDto,
    file: File,
): Promise<MessageDocumentDto> => {
    const metadata = await getVideoMetadata(file).catch(() => undefined);
    const poster =
        metadata?.poster && metadata.poster.size <= MAX_VIDEO_POSTER_SIZE
            ? metadata.poster
            : undefined;
    return {
        ...document,
        url: URL.createObjectURL(file),
        width: metadata?.width,
        height: metadata?.height,
        duration: metadata?.duration,
        posterUrl: poster && URL.createObjectURL(poster),
        posterFile: poster,
    };
};

export const mapUploadFilesToMessageDocuments = async (
    files: UploadFile[],
    messageType: AttachmentMessageType,
): Promise<MessageDocumentDto[]> =>
    Promise.all(
        files.map(async (file) => {
            const documentType =
                getAttachmentDocumentType(
                    { type: file.type ?? '' },
                    messageType,
                ) ?? 'FILE';
            const document = {
                temporaryId: crypto.randomUUID(),
                name: file.name,
                fileName: file.name,
                size: file.size ?? 0,
                contentType: file.type || undefined,
                documentType,
                url: file.url ?? file.thumbUrl ?? '',
                createdAt: dayjs().toISOString(),
                file,
            } as MessageDocumentDto;

            if (!file.originFileObj) {
                return document;
            }
            if (documentType === 'IMAGE') {
                return mapImageFileToMessageDocument(
                    document,
                    file.originFileObj,
                );
            }
            if (documentType === 'VIDEO') {
                return mapVideoFileToMessageDocument(
                    document,
                    file.originFileObj,
                );
            }
            return document;
        }),
    );

export const mapMessageDocumentsFilesToSendMessageDocuments = (
    documents: MessageDocumentDto[],
): SendMessageDocumentDto[] =>
    documents.map(
        ({
            temporaryId,
            fileName,
            size,
            contentType,
            width,
            height,
            duration,
            posterFile,
        }) => ({
            temporaryId: temporaryId || crypto.randomUUID(),
            fileName,
            size,
            contentType,
            width,
            height,
            duration,
            posterSize: posterFile?.size,
            posterContentType: posterFile?.type,
            uploadInParts: true,
        }),
    );

export const isMediaDocument = ({ documentType }: MessageDocumentDto) =>
    documentType === 'IMAGE' || documentType === 'VIDEO';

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

export const isMessageDocumentArray = (
    value: unknown,
): value is MessageDocumentDto[] => isArrayOf(value, isMessageDocument);
