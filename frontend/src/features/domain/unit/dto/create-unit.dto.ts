import { IdDto } from 'features/common';

import { CustomFieldDto } from 'features/domain/custom-field';
import { ModelReferenceDto } from 'features/domain/model';

export interface CreateUnitDto {
    serialNumber: string;
    yearOfProduction: number;
    description?: string;
    model: ModelReferenceDto;
    equipmentType: IdDto;
    location: IdDto;
    contract?: IdDto;
    customFields?: CustomFieldDto[];
}
