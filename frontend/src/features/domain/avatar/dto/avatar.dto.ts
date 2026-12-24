import { AvatarSize } from 'features/domain/avatar';
import { DocumentDto } from 'features/domain/document';

export interface AvatarItemDto {
    id: number;
    document: DocumentDto;
    avatarSize: AvatarSize;
}

export interface AvatarDto {
    id: number;
    items: AvatarItemDto[];
}
