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

export const getDocumentType = (document?: DocumentDto): string | null => {
    if (!document) {
        return null;
    }
    const fileName = document.fileName || document.name;
    const ext = fileName.split('.').pop()?.toLowerCase();
    if (!ext) {
        return null;
    }
    return ext.toUpperCase();
};

export const getDocumentSize = (document?: DocumentDto): string | null => {
    if (!document || !document.size) {
        return null;
    }
    const { size } = document;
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
