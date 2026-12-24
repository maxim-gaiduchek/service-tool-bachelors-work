import { CustomFieldDto } from 'features/domain/custom-field';

export interface CreateRegionDto {
    name: string;
    description?: string;
    customFields?: CustomFieldDto[];
}
