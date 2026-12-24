import { IdDto } from 'features/common';

export interface CreateModelDto {
    name: string;
    description?: string;
    manufacturer: IdDto;
}

export type ModelReferenceDto = IdDto | CreateModelDto;
