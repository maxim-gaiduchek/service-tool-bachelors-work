import { CustomFieldDto } from 'features/domain/custom-field';

export interface CreateCompanyDto {
    name: string;
    address: string;
    registrationNumber?: string;
    description?: string;
    customFields?: CustomFieldDto[];
}
