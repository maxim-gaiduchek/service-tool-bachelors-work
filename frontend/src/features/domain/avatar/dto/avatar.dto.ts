import { DocumentDto } from 'features/domain/document';

export interface AvatarItemDto {
    id: number;
    document: DocumentDto;
}

export interface AvatarDto {
    id: number;
    items: AvatarItemDto[];
}
