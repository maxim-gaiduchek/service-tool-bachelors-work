import { CustomFieldDto } from 'features/domain/custom-field';

export interface UpdateRegionDto {
    name: string;
    description?: string;
    customFields?: CustomFieldDto[];
}
