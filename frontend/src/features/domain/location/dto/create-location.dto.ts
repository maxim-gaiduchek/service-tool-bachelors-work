import { IdDto } from 'features/common';

import { CustomFieldDto } from 'features/domain/custom-field';

export interface CreateLocationDto {
    name: string;
    description?: string;
    address?: string;
    region: IdDto;
    company: IdDto;
    customFields?: CustomFieldDto[];
}
