import { CustomFieldEntityType } from 'features/domain/custom-field/types';
import { Role } from 'features/domain/user';

export interface CustomFieldDto {
    id?: number;
    key: string;
    value: string;
    visibleRoles?: Role[];
}

export interface UpdateCustomFieldsDto {
    customFields: CustomFieldDto[];
}

export interface CustomFieldEntity {
    entityType: CustomFieldEntityType;
    entityId: number;
}
