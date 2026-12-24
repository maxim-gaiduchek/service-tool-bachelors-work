import { CustomFieldDto } from 'features/domain/custom-field';

export interface UpdateCompanyDto {
    name: string;
    address: string;
    registrationNumber?: string;
    description?: string;
    customFields?: CustomFieldDto[];
}
