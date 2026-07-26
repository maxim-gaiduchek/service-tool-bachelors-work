import { DocumentDto } from 'features/domain/document';
import { UnitDocumentType } from 'features/domain/unit/document';

export interface UnitDocumentDto {
    id: number;
    name: string;
    description?: string;
    type: UnitDocumentType;
    link?: string;
    document?: DocumentDto;
    createdAt: string;
}
