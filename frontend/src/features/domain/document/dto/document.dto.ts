import { DocumentAccessType, DocumentTypes } from 'features/domain/document';

export interface DocumentDto {
    id: number;
    name: string;
    fileName: string;
    size: number;
    documentType: DocumentTypes;
    description?: string;
    accessType: DocumentAccessType;
    s3ObjectName: string;
    width?: number;
    height?: number;
}
