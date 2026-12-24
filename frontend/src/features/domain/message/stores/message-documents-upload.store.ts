import { useSyncExternalStore } from 'react';

import { UploadFile } from 'antd';

import type { UUID } from 'features/common';
import {
    uploadPartsToPresignedUrls,
    uploadToPresignedUrl,
} from 'features/files';

import {
    messageApi,
    MessageDocumentDto,
    MessageDocumentUploadProgress,
} from 'features/domain/message';

const PARALLEL_UPLOADS = 3;
const DOCUMENT_CACHE_MAX_AGE = 600;
const CACHE_CONTROL_HEADERS = {
    'Cache-Control': `private, max-age=${DOCUMENT_CACHE_MAX_AGE}`,
};

type UploadableMessageDocument = MessageDocumentDto & {
    temporaryId: UUID;
    file: UploadFile & {
        originFileObj: NonNullable<UploadFile['originFileObj']>;
    };
};

interface MessageDocumentUpload {
    messageId: UUID;
    document: UploadableMessageDocument;
    uploadedParts: Map<number, string>;
    posterUploaded: boolean;
}

const uploadsById = new Map<UUID, MessageDocumentUpload>();
const progressById = new Map<UUID, MessageDocumentUploadProgress>();
const listeners = new Set<() => void>();

const setProgress = (
    temporaryId: UUID,
    progress: MessageDocumentUploadProgress,
) => {
    progressById.set(temporaryId, progress);
    listeners.forEach((listener) => listener());
};

const subscribe = (listener: () => void) => {
    listeners.add(listener);
    return () => {
        listeners.delete(listener);
    };
};

const isUploadableDocument = (
    document: MessageDocumentDto,
): document is UploadableMessageDocument =>
    !!document.temporaryId &&
    (!!document.uploadUrl || !!document.uploadParts?.length) &&
    !!document.file?.originFileObj;

// The poster is optional: the message does not wait for it, a failed poster upload only loses the preview frame
const uploadPoster = async (upload: MessageDocumentUpload) => {
    const { posterUploadUrl, posterFile } = upload.document;
    if (upload.posterUploaded || !posterUploadUrl || !posterFile) {
        return;
    }
    try {
        await uploadToPresignedUrl(posterUploadUrl, posterFile, {
            contentType: posterFile.type,
            headers: CACHE_CONTROL_HEADERS,
        });
        // eslint-disable-next-line no-param-reassign
        upload.posterUploaded = true;
    } catch {
        // the video is still sent without a poster
    }
};

const uploadFile = async (
    { messageId, document, uploadedParts }: MessageDocumentUpload,
    onProgress: (loaded: number) => void,
) => {
    const file = document.file.originFileObj;
    if (document.uploadParts?.length) {
        const parts = await uploadPartsToPresignedUrls(
            file,
            document.uploadParts,
            { uploadedParts, onProgress },
        );
        await messageApi.completeDocumentUpload(messageId, document.id, parts);
        return;
    }
    await uploadToPresignedUrl(document.uploadUrl!, file, {
        contentType: document.contentType || file.type || undefined,
        headers:
            document.documentType === 'IMAGE'
                ? CACHE_CONTROL_HEADERS
                : undefined,
        onProgress,
    });
};

const uploadDocument = async (
    upload: MessageDocumentUpload,
): Promise<boolean> => {
    const { temporaryId, size } = upload.document;
    const setLoaded = (loaded: number) =>
        setProgress(temporaryId, {
            percent: size ? Math.min(Math.round((loaded / size) * 100), 99) : 0,
            status: 'uploading',
        });
    setLoaded(0);
    try {
        await uploadPoster(upload);
        await uploadFile(upload, setLoaded);
        setProgress(temporaryId, { percent: 100, status: 'done' });
        uploadsById.delete(temporaryId);
        return true;
    } catch {
        setProgress(temporaryId, {
            percent: progressById.get(temporaryId)?.percent ?? 0,
            status: 'error',
        });
        return false;
    }
};

export const uploadMessageDocuments = async (
    messageId: UUID,
    documents: MessageDocumentDto[] | undefined,
): Promise<void> => {
    const queue: MessageDocumentUpload[] = (documents ?? [])
        .filter(isUploadableDocument)
        .map((document) => ({
            messageId,
            document,
            uploadedParts: new Map(),
            posterUploaded: false,
        }));
    queue.forEach((upload) => {
        uploadsById.set(upload.document.temporaryId, upload);
        setProgress(upload.document.temporaryId, {
            percent: 0,
            status: 'waiting',
        });
    });

    let failed = 0;
    const worker = async () => {
        for (let upload = queue.shift(); upload; upload = queue.shift()) {
            // eslint-disable-next-line no-await-in-loop
            if (!(await uploadDocument(upload))) {
                failed += 1;
            }
        }
    };
    await Promise.all(Array.from({ length: PARALLEL_UPLOADS }, worker));

    if (failed > 0) {
        throw new Error(`${failed} message document(s) failed to upload`);
    }
};

export const retryMessageDocumentUpload = async (temporaryId: UUID) => {
    const upload = uploadsById.get(temporaryId);
    if (!upload || !(await uploadDocument(upload))) {
        throw new Error('Message document failed to upload');
    }
};

export const canRetryMessageDocumentUpload = (temporaryId: UUID | undefined) =>
    !!temporaryId && uploadsById.has(temporaryId);

export const useMessageDocumentUploadProgress = (
    temporaryId: UUID | undefined,
): MessageDocumentUploadProgress | undefined =>
    useSyncExternalStore(subscribe, () =>
        temporaryId ? progressById.get(temporaryId) : undefined,
    );
