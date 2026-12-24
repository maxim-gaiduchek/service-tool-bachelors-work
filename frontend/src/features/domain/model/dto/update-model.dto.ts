import { IdDto } from 'features/common';

export interface UpdateModelDto {
    name: string;
    description?: string;
    manufacturer: IdDto;
}
