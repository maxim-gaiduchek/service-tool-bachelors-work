import { DocumentAccessType, DocumentType } from 'features/domain/document';

export interface DocumentDto {
    id: number;
    name: string;
    fileName: string;
    size: number;
    documentType: DocumentType;
    description?: string;
    accessType: DocumentAccessType;
    s3ObjectName: string;
    width?: number;
    height?: number;
    contentType?: string;
    duration?: number;
}

export interface DocumentUploadPartDto {
    partNumber: number;
    size: number;
    url: string;
}

export interface UploadedDocumentPartDto {
    partNumber: number;
    eTag: string;
}
