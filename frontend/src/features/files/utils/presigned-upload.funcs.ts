import axios from 'axios';

// Presigned S3 URLs: the shared clients would add auth headers and break the signature

export interface PresignedUploadPart {
    partNumber: number;
    size: number;
    url: string;
}

export interface UploadedPart {
    partNumber: number;
    eTag: string;
}

interface PresignedUploadOptions {
    onProgress?: (loaded: number) => void;
}

export const uploadToPresignedUrl = async (
    url: string,
    file: Blob,
    {
        contentType,
        headers,
        onProgress,
    }: PresignedUploadOptions & {
        contentType?: string;
        headers?: Record<string, string>;
    } = {},
) => {
    await axios.put(url, file, {
        headers: {
            ...(contentType && { 'Content-Type': contentType }),
            ...headers,
        },
        onUploadProgress: ({ loaded }) => onProgress?.(loaded),
    });
};

const uploadPartToPresignedUrl = async (
    url: string,
    part: Blob,
    onProgress: (loaded: number) => void,
): Promise<string> => {
    const { headers } = await axios.put(url, part, {
        onUploadProgress: ({ loaded }) => onProgress(loaded),
    });
    const eTag = headers.etag;
    if (typeof eTag !== 'string' || !eTag) {
        throw new Error('Uploaded part has no ETag (check the bucket CORS)');
    }
    return eTag;
};

export const uploadPartsToPresignedUrls = async (
    file: Blob,
    parts: PresignedUploadPart[],
    {
        uploadedParts = new Map<number, string>(),
        concurrency = 3,
        onProgress,
    }: PresignedUploadOptions & {
        uploadedParts?: Map<number, string>;
        concurrency?: number;
    } = {},
): Promise<UploadedPart[]> => {
    const sortedParts = [...parts].sort((a, b) => a.partNumber - b.partNumber);
    const offsets = new Map<number, number>();
    sortedParts.reduce((offset, { partNumber, size }) => {
        offsets.set(partNumber, offset);
        return offset + size;
    }, 0);
    const loadedByPart = new Map<number, number>(
        sortedParts
            .filter(({ partNumber }) => uploadedParts.has(partNumber))
            .map(({ partNumber, size }) => [partNumber, size]),
    );
    const reportProgress = () =>
        onProgress?.(
            [...loadedByPart.values()].reduce((sum, value) => sum + value, 0),
        );

    const queue = sortedParts.filter(
        ({ partNumber }) => !uploadedParts.has(partNumber),
    );
    const uploadPart = async ({
        partNumber,
        size,
        url,
    }: PresignedUploadPart) => {
        const offset = offsets.get(partNumber) ?? 0;
        const eTag = await uploadPartToPresignedUrl(
            url,
            file.slice(offset, offset + size),
            (loaded) => {
                loadedByPart.set(partNumber, loaded);
                reportProgress();
            },
        );
        uploadedParts.set(partNumber, eTag);
        loadedByPart.set(partNumber, size);
        reportProgress();
    };
    const worker = async () => {
        for (let part = queue.shift(); part; part = queue.shift()) {
            // eslint-disable-next-line no-await-in-loop
            await uploadPart(part);
        }
    };
    await Promise.all(Array.from({ length: concurrency }, worker));

    return sortedParts.map(({ partNumber }) => ({
        partNumber,
        eTag: uploadedParts.get(partNumber)!,
    }));
};
