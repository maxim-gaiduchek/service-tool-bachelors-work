import { DocumentDto } from 'features/domain/document/dto';

const fileTypeMap: Record<string, string> = {
    pdf: 'PDF',
    png: 'PNG image',
    jpg: 'JPG image',
    jpeg: 'JPEG image',
    doc: 'Word document',
    docx: 'Word document',
    xls: 'Excel',
    xlsx: 'Excel',
};

export const formatDocumentType = (fileName: string | undefined) => {
    const ext = fileName?.split('.').pop()?.toLowerCase();
    if (!ext) {
        return null;
    }
    return ext.toUpperCase();
};

export const getDocumentType = (document?: DocumentDto): string | null => {
    if (!document) {
        return null;
    }
    const fileName = document.fileName || document.name;
    return formatDocumentType(fileName);
};

export const formatDocumentSize = (size: number | undefined): string | null => {
    if (size == null) {
        return null;
    }
    if (size < 1024) {
        return `${size} B`;
    }
    if (size < 1024 * 1024) {
        return `${(size / 1024).toFixed(2)} KB`;
    }
    if (size < 1024 * 1024 * 1024) {
        return `${(size / (1024 * 1024)).toFixed(2)} MB`;
    }
    return `${(size / (1024 * 1024 * 1024)).toFixed(2)} GB`;
};

export const getDocumentSize = (
    document: DocumentDto | undefined,
): string | null => {
    if (!document) {
        return null;
    }
    return formatDocumentSize(document.size);
};

const formatTimePart = (value: number) => value.toString().padStart(2, '0');

export const formatDocumentDuration = (
    duration: number | undefined,
): string | null => {
    if (!duration || !Number.isFinite(duration) || duration < 0) {
        return null;
    }
    const totalSeconds = Math.round(duration);
    const hours = Math.floor(totalSeconds / 3600);
    const minutes = Math.floor((totalSeconds % 3600) / 60);
    const seconds = totalSeconds % 60;
    if (hours > 0) {
        return `${hours}:${formatTimePart(minutes)}:${formatTimePart(seconds)}`;
    }
    return `${minutes}:${formatTimePart(seconds)}`;
};
